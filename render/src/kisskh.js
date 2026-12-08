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
 * The artwork that kisskh hands out is a TMDB landscape banner
 * (.../t/p/w1000_and_h563_face/<file>.jpg). The same file name also exists as
 * the original portrait poster, which is what the hero carousel shows.
 */
function portraitArt(thumbnail) {
  if (!thumbnail) return '';
  const file = String(thumbnail).split('/').pop();
  if (!file) return '';
  return `https://image.tmdb.org/t/p/w780/${file}`;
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
    poster: thumbnail,
    art: portraitArt(thumbnail),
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
