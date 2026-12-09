/**
 * kisskh JSON API client.
 *
 * These are the exact endpoints (and query parameters) that the in-app
 * extensions use, so the website catalogue stays identical to what the app
 * shows:
 *
 *   Server_for_Korean_insta/KisskhProvider/src/main/kotlin/com/Phisher98/
 *     KisskhProvider.kt  ->  getMainPage(): $mainUrl/api/DramaList/List?page=$page&$request.data
 *     KisskhProvider.kt  ->  search():      $mainUrl/api/DramaList/Search?q=$query&type=0
 *     KisskhProvider.kt  ->  load():        $mainUrl/api/DramaList/Drama/{id}?isq=false
 *
 * Only catalogue metadata is read here: title, artwork, episode count and the
 * public detail link. No stream, subtitle or decryption endpoint is called.
 */

const BASE = (process.env.KISSKH_BASE || 'https://kisskh.is').replace(/\/+$/, '');
const UA =
  process.env.KISSKH_UA ||
  'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';
const TIMEOUT_MS = Number(process.env.KISSKH_TIMEOUT_MS || 15000);

async function getJson(path) {
  const res = await fetch(BASE + path, {
    headers: {
      'User-Agent': UA,
      Accept: 'application/json',
      Referer: BASE + '/'
    },
    redirect: 'follow',
    signal: AbortSignal.timeout(TIMEOUT_MS)
  });
  if (!res.ok) throw new Error(`kisskh responded ${res.status} for ${path}`);
  const text = await res.text();
  try {
    return JSON.parse(text);
  } catch {
    throw new Error(`kisskh returned non-JSON for ${path}`);
  }
}

/**
 * The artwork that kisskh hands out is not always a TMDB banner: some rows
 * point at the plain image hosts (kissimge1.site, fragrancecdn1.site, the
 * iqiyi CDN) and some are wrapped in an image proxy (serveproxy.com,
 * wsrv.nl). The urls also come back as plain http about half the time, which
 * a browser refuses to load on an https page.
 *
 * Every row therefore gets a short list of candidates, best first, and the
 * first one that actually serves an image is published:
 *
 *   art     - the landscape banner the hero carousel shows
 *   poster  - the card image for the catalogue rows
 */
const TMDB_HOSTS = new Set(['image.tmdb.org', 'media.themoviedb.org']);

/**
 * The TMDB file name, when the url points at TMDB. TMDB ids never contain a
 * dash, the other hosts use uuid file names - so a dash means "not TMDB" and
 * rebuilding the url on image.tmdb.org would only produce a 404.
 */
function tmdbFile(url) {
  try {
    const parsed = new URL(url);
    if (!TMDB_HOSTS.has(parsed.hostname)) return '';
    const file = parsed.pathname.split('/').pop() || '';
    if (!/\.jpe?g$/i.test(file)) return '';
    const id = file.replace(/\.jpe?g$/i, '');
    if (!id || id.includes('-')) return '';
    return file;
  } catch {
    return '';
  }
}

/** The real image behind a "?url=" proxy wrapper, if there is one. */
function proxyTarget(url) {
  try {
    const parsed = new URL(url);
    const target = parsed.searchParams.get('url');
    if (!target) return '';
    return /^https?:\/\//i.test(target)
      ? target.replace(/^http:\/\//i, 'https://')
      : 'https://' + target.replace(/^\/+/, '');
  } catch {
    return '';
  }
}

function imageCandidates(thumbnail, kind) {
  const raw = String(thumbnail || '').trim();
  if (!raw) return [];
  const https = raw.replace(/^http:\/\//i, 'https://');
  if (!/^https:\/\//i.test(https)) return [];

  const list = [];
  const add = (value) => {
    if (!value || !/^https:\/\//i.test(value)) return;
    if (!list.includes(value)) list.push(value);
  };

  const file = tmdbFile(https);
  if (file) {
    // The banner (1000x563) is what the hero shows; the narrower one is
    // enough for a catalogue card and is a lot lighter to download.
    if (kind === 'art') {
      add(`https://image.tmdb.org/t/p/w1000_and_h563_face/${file}`);
      add(`https://image.tmdb.org/t/p/w780/${file}`);
    } else {
      add(`https://image.tmdb.org/t/p/w500/${file}`);
      add(`https://image.tmdb.org/t/p/w780/${file}`);
    }
  }

  add(proxyTarget(https));
  add(https);
  return list;
}

function detailLink(title, id) {
  const slug = String(title || '')
    .replace(/[^a-zA-Z0-9]/g, '-')
    .replace(/-+/g, '-');
  return `${BASE}/Drama/${slug}?id=${id}`;
}

function normalize(row) {
  if (!row || row.id == null) return null;
  const title = String(row.title || '').trim();
  if (!title) return null;
  // The extension hides RAW entries when adult content is disabled; keep the
  // same rule here so the website never surfaces them.
  const label = String(row.label || '').trim();
  if (label.toUpperCase().includes('RAW')) return null;
  const thumbnail = String(row.thumbnail || '').trim();
  return {
    id: row.id,
    title,
    episodes: Number(row.episodesCount) || 0,
    label,
    poster: '',
    art: '',
    // Filled in by the image resolver, then stripped from the payload.
    posterCandidates: imageCandidates(thumbnail, 'poster'),
    artCandidates: imageCandidates(thumbnail, 'art'),
    url: detailLink(title, row.id)
  };
}

/** GET /api/DramaList/List?page=N&type=&sub=&country=&status=&order= */
export async function fetchList(query, page = 1) {
  const json = await getJson(`/api/DramaList/List?page=${page}&${query}`);
  const rows = Array.isArray(json?.data) ? json.data : [];
  return rows.map(normalize).filter(Boolean);
}

/** GET /api/DramaList/Search?q=&type=0 */
export async function search(term) {
  const json = await getJson(`/api/DramaList/Search?q=${encodeURIComponent(term)}&type=0`);
  const rows = Array.isArray(json) ? json : Array.isArray(json?.data) ? json.data : [];
  return rows.map(normalize).filter(Boolean);
}

/** GET /api/DramaList/Drama/{id}?isq=false */
export async function fetchDetail(id) {
  const json = await getJson(`/api/DramaList/Drama/${encodeURIComponent(id)}?isq=false`);
  const item = normalize(json);
  if (!item) return null;
  return {
    ...item,
    description: typeof json.description === 'string' ? json.description : '',
    releaseDate: typeof json.releaseDate === 'string' ? json.releaseDate : '',
    status: typeof json.status === 'string' ? json.status : '',
    type: typeof json.type === 'string' ? json.type : '',
    country: typeof json.country === 'string' ? json.country : ''
  };
}

export const KISSKH_BASE = BASE;
