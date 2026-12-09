/**
 * JOSEN content service.
 *
 * A tiny zero-dependency Node service for Render. It crawls the kisskh
 * catalogue at most once every TTL (24h by default) and serves the result as
 * JSON to the landing page running on Cloudflare Workers.
 *
 *   GET /api/health          service + snapshot status
 *   GET /api/catalog         full payload (shelves + carousel)
 *   GET /api/carousel        carousel items only
 *   GET /api/shelf/:key      one shelf (popular | latest-films | latest-series | upcoming)
 *   GET /                    service index
 *
 * The free Render tier sleeps after ~15 minutes of inactivity, so a cold
 * start has to be cheap: the snapshot is kept on disk between restarts of the
 * same instance and the service answers /api/health immediately while the
 * first crawl runs in the background.
 */

import http from 'node:http';
import path from 'node:path';
import { buildCatalog, SHELVES } from './src/catalog.js';
import { CatalogStore } from './src/store.js';

const PORT = Number(process.env.PORT || 10000);
const TTL_HOURS = Number(process.env.CACHE_TTL_HOURS || 24);
const CACHE_FILE =
  process.env.CACHE_FILE || path.join(process.cwd(), '.cache', 'catalog.json');

const store = new CatalogStore({
  ttlMs: TTL_HOURS * 60 * 60 * 1000,
  file: CACHE_FILE,
  refresh: buildCatalog
});

const CORS = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'GET, HEAD, OPTIONS',
  'Access-Control-Allow-Headers': 'Content-Type',
  'Access-Control-Max-Age': '86400'
};

function send(res, status, body, headers = {}) {
  const payload = typeof body === 'string' ? body : JSON.stringify(body, null, 2);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Content-Length': Buffer.byteLength(payload),
    'X-Content-Type-Options': 'nosniff',
    ...CORS,
    ...headers
  });
  res.end(payload);
}

async function handle(req, res) {
  const url = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
  const route = url.pathname.replace(/\/+$/, '') || '/';

  if (req.method === 'OPTIONS') {
    res.writeHead(204, CORS);
    res.end();
    return;
  }
  if (req.method !== 'GET' && req.method !== 'HEAD') {
    send(res, 405, { error: 'method not allowed' }, { Allow: 'GET, HEAD, OPTIONS' });
    return;
  }

  if (route === '/api/health') {
    send(res, 200, { service: 'josen-content', ...store.status() });
    return;
  }

  if (route === '/api/catalog' || route === '/') {
    const payload = await store.ensure();
    if (!payload) {
      send(res, 503, { error: 'catalogue not ready', ...store.status() });
      return;
    }
    // The payload only carries the catalogue itself. Diagnostic values such as
    // the snapshot age change on every request and would make the response
    // look different to anyone caching it (/api/health is where they belong).
    send(res, 200, {
      ...payload,
      ttlHours: TTL_HOURS
    }, { 'Cache-Control': 'public, max-age=300, stale-while-revalidate=86400' });
    return;
  }

  if (route === '/api/carousel') {
    const payload = await store.ensure();
    if (!payload) {
      send(res, 503, { error: 'catalogue not ready', ...store.status() });
      return;
    }
    send(res, 200, {
      updatedAt: payload.updatedAt,
      items: payload.carousel.items
    }, { 'Cache-Control': 'public, max-age=300, stale-while-revalidate=86400' });
    return;
  }

  if (route.startsWith('/api/shelf/')) {
    const key = decodeURIComponent(route.slice('/api/shelf/'.length));
    const payload = await store.ensure();
    const shelf = payload?.shelves?.[key];
    if (!shelf) {
      send(res, 404, { error: 'unknown shelf', available: SHELVES.map((s) => s.key) });
      return;
    }
    send(res, 200, { updatedAt: payload.updatedAt, ...shelf });
    return;
  }

  send(res, 404, { error: 'not found' });
}

const server = http.createServer((req, res) => {
  handle(req, res).catch((err) => {
    send(res, 500, { error: String(err && err.message ? err.message : err) });
  });
});

// Refresh once the snapshot goes stale, and keep an eye on it every hour so a
// long-lived instance still rotates the catalogue on schedule.
const SWEEP_MS = 60 * 60 * 1000;
setInterval(() => {
  if (!store.isFresh()) store.refreshInBackground();
}, SWEEP_MS).unref();

await store.init();

server.listen(PORT, () => {
  console.log(`josen-content listening on :${PORT} (ttl ${TTL_HOURS}h, cache ${CACHE_FILE})`);
});
