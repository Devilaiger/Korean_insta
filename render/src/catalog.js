/**
 * Catalogue assembly.
 *
 * The shelves mirror the in-app home rows (KisskhProvider.mainPage) so the
 * website shows the same ordering the app would show, and are keyed to the
 * anchors that already exist in the landing page markup:
 *
 *   popular      -> #popular      Popular films
 *   latest-films -> #new-films    Latest films
 *   latest-series-> #new-series   Latest series
 *   upcoming     -> #upcoming     Upcoming
 *   carousel     -> hero poster carousel (fresh Korean dramas)
 */

import { fetchList } from './kisskh.js';
import { resolveItems } from './images.js';

export const SHELVES = [
  {
    key: 'popular',
    label: 'Popular films',
    query: 'type=2&sub=0&country=2&status=0&order=1',
    pages: 2,
    limit: 12
  },
  {
    key: 'latest-films',
    label: 'Latest films',
    query: 'type=2&sub=0&country=2&status=0&order=2',
    pages: 1,
    limit: 12
  },
  {
    key: 'latest-series',
    label: 'Latest series',
    query: 'type=1&sub=0&country=2&status=0&order=2',
    pages: 1,
    limit: 12
  },
  {
    key: 'upcoming',
    label: 'Upcoming',
    query: 'type=0&sub=0&country=0&status=3&order=2',
    pages: 1,
    limit: 12
  },
  {
    key: 'carousel',
    label: 'Fresh on kisskh',
    query: 'type=0&sub=0&country=2&status=0&order=2',
    pages: 1,
    limit: 10
  }
];

function dedupe(items) {
  const seen = new Set();
  const out = [];
  for (const item of items) {
    if (!item || seen.has(item.id)) continue;
    seen.add(item.id);
    out.push(item);
  }
  return out;
}

/** Fetch every shelf. Throws on the first upstream failure so the caller can
 *  keep serving the previous snapshot instead of publishing a partial one. */
export async function buildCatalog() {
  const shelves = {};
  const carousel = [];

  for (const shelf of SHELVES) {
    const collected = [];
    for (let page = 1; page <= shelf.pages; page++) {
      const rows = await fetchList(shelf.query, page);
      collected.push(...rows);
      if (rows.length === 0) break;
    }
    const items = dedupe(collected).slice(0, shelf.limit);
    // Pick the artwork that really loads before anything is published: a dead
    // url would leave the visitor with the fallback picture instead.
    const resolved = await resolveItems(items);
    if (shelf.key === 'carousel') {
      carousel.push(...resolved);
    } else {
      shelves[shelf.key] = { key: shelf.key, label: shelf.label, items: resolved };
    }
  }

  return {
    updatedAt: new Date().toISOString(),
    source: 'kisskh',
    shelves,
    carousel: { key: 'carousel', label: 'Fresh on kisskh', items: carousel }
  };
}
