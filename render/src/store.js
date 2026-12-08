/**
 * Snapshot store.
 *
 * The whole point of running this on Render is that kisskh is hit rarely:
 * one refresh per TTL (24h by default) and then plain JSON reads. A snapshot
 * is kept in memory for the life of the instance and mirrored to disk so a
 * restart inside the same instance does not have to re-crawl upstream.
 *
 * Render's free tier wipes the filesystem when an instance is recycled, so the
 * disk copy is always optional - the store works fine without it.
 */

import fs from 'node:fs/promises';
import path from 'node:path';

export class CatalogStore {
  constructor({ ttlMs, file, refresh }) {
    this.ttlMs = ttlMs;
    this.file = file;
    this.refreshFn = refresh;
    this.data = null;
    this.updatedAt = 0;
    this.lastError = '';
    this.pending = null;
  }

  get ageMs() {
    return this.updatedAt ? Date.now() - this.updatedAt : Infinity;
  }

  isFresh() {
    return Boolean(this.data) && this.ageMs < this.ttlMs;
  }

  /** Load the on-disk snapshot (if any) and refresh when it is missing or old. */
  async init() {
    await this.loadFromDisk();
    if (!this.isFresh()) this.refreshInBackground();
  }

  async loadFromDisk() {
    if (!this.file) return;
    try {
      const raw = await fs.readFile(this.file, 'utf8');
      const parsed = JSON.parse(raw);
      if (parsed && parsed.payload && parsed.updatedAt) {
        this.data = parsed.payload;
        this.updatedAt = Number(parsed.updatedAt) || 0;
      }
    } catch (err) {
      if (err.code !== 'ENOENT') this.lastError = String(err.message || err);
    }
  }

  async saveToDisk() {
    if (!this.file) return;
    try {
      await fs.mkdir(path.dirname(this.file), { recursive: true });
      await fs.writeFile(
        this.file,
        JSON.stringify({ updatedAt: this.updatedAt, payload: this.data }),
        'utf8'
      );
    } catch (err) {
      this.lastError = String(err.message || err);
    }
  }

  /** Refresh, but never run two crawls at the same time. */
  refreshInBackground() {
    if (this.pending) return this.pending;
    this.pending = (async () => {
      try {
        const payload = await this.refreshFn();
        this.data = payload;
        this.updatedAt = Date.now();
        this.lastError = '';
        await this.saveToDisk();
      } catch (err) {
        // Keep the previous snapshot: a stale catalogue beats an empty one.
        this.lastError = String(err && err.message ? err.message : err);
      } finally {
        this.pending = null;
      }
      return this.data;
    })();
    return this.pending;
  }

  /**
   * Used by the request handler: returns the current snapshot, waiting for an
   * in-flight refresh only when there is nothing to serve yet.
   */
  async ensure(limitMs = 20000) {
    if (this.isFresh()) return this.data;
    if (this.pending) {
      await Promise.race([
        this.pending,
        new Promise((resolve) => setTimeout(resolve, limitMs).unref?.())
      ]);
      if (this.data) return this.data;
    }
    await this.refreshInBackground();
    return this.data;
  }

  status() {
    return {
      ok: Boolean(this.data),
      stale: !this.isFresh(),
      updatedAt: this.updatedAt ? new Date(this.updatedAt).toISOString() : null,
      ageMs: this.updatedAt ? this.ageMs : null,
      ttlHours: Math.round((this.ttlMs / 3600000) * 10) / 10,
      lastError: this.lastError || null
    };
  }
}
