/**
 * Image resolution.
 *
 * kisskh hands out artwork from several hosts, some of it behind an image
 * proxy and some of it as plain http. Rebuilding those urls blindly produced
 * dead links: a TMDB url for an image that only exists on another host, or an
 * http url that the browser refuses to load on an https page.
 *
 * So every row carries a list of candidates, and the first one that really
 * serves an image is published. The check runs once per crawl (every 24
 * hours), not per visitor, so it costs a few dozen small requests a day.
 */

const TIMEOUT_MS = Number(process.env.IMAGE_PROBE_TIMEOUT_MS || 8000);
const UA =
  process.env.KISSKH_UA ||
  'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';
const CONCURRENCY = 6;

/** Does the url answer with an image? */
async function servesImage(url) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS);
  try {
    const response = await fetch(url, {
      signal: controller.signal,
      redirect: 'follow',
      headers: { Range: 'bytes=0-64', 'User-Agent': UA, Accept: 'image/*' }
    });
    if (!response.ok) return false;
    const type = (response.headers.get('content-type') || '').toLowerCase();
    if (!type.startsWith('image/')) return false;
    if (response.body) await response.body.cancel();
    return true;
  } catch {
    return false;
  } finally {
    clearTimeout(timer);
  }
}

/** The first candidate that serves an image, or an empty string. */
export async function resolveImage(candidates) {
  for (const url of candidates || []) {
    if (await servesImage(url)) return url;
  }
  return '';
}

/**
 * Fill in poster and art for one item and drop the candidate lists from the
 * published payload.
 */
export async function resolveItem(item) {
  const [poster, art] = await Promise.all([
    resolveImage(item.posterCandidates),
    resolveImage(item.artCandidates)
  ]);
  const { posterCandidates, artCandidates, ...rest } = item;
  return {
    ...rest,
    poster,
    // The hero falls back to the card image when the banner is unreachable.
    art: art || poster
  };
}

/** Resolve many items, a few at a time. */
export async function resolveItems(items) {
  const out = new Array(items.length);
  let index = 0;
  const worker = async () => {
    while (index < items.length) {
      const current = index++;
      out[current] = await resolveItem(items[current]);
    }
  };
  await Promise.all(
    Array.from({ length: Math.min(CONCURRENCY, items.length) }, () => worker())
  );
  return out;
}
