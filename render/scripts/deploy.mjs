#!/usr/bin/env node
/**
 * Trigger a deploy of the Render web service.
 *
 * Uses the public Render REST API, which is what the official CLI wraps, so
 * it also runs unchanged inside GitHub Actions.
 *
 *   RENDER_API_KEY     optional - Render API key (Dashboard -> Account Settings -> API Keys)
 *   RENDER_SERVICE_ID  optional - service id; looked up by name when omitted
 *   RENDER_SERVICE_NAME optional - service name, defaults to "josen-content"
 *
 * Usage: node render/scripts/deploy.mjs [--strict]
 *
 * Without an API key the script exits 0 and reports that it was skipped: the
 * service carries "auto deploy", so a push to the connected branch already
 * rebuilds it and the key is only needed to force a deploy by hand. Pass
 * --strict to turn a missing key into an error instead.
 */

const API = 'https://api.render.com/v1';
const key = process.env.RENDER_API_KEY;
const wantedName = process.env.RENDER_SERVICE_NAME || 'josen-content';
const strict = process.argv.includes('--strict');

if (!key) {
  const message =
    'RENDER_API_KEY is not set - skipping the manual deploy. The service auto-deploys on push; ' +
    'add RENDER_API_KEY as a repository secret to deploy on demand.';
  if (strict) {
    console.error(message);
    process.exit(2);
  }
  console.log(message);
  process.exit(0);
}

const headers = {
  Authorization: `Bearer ${key}`,
  Accept: 'application/json',
  'Content-Type': 'application/json'
};

async function api(path, init = {}) {
  const res = await fetch(API + path, { ...init, headers: { ...headers, ...(init.headers || {}) } });
  const text = await res.text();
  let body = null;
  try {
    body = text ? JSON.parse(text) : null;
  } catch {
    body = { raw: text };
  }
  if (!res.ok) {
    throw new Error(`Render API ${res.status}: ${JSON.stringify(body)}`);
  }
  return body;
}

async function resolveServiceId() {
  if (process.env.RENDER_SERVICE_ID) return process.env.RENDER_SERVICE_ID;
  const list = await api('/services?limit=100');
  const services = Array.isArray(list) ? list : list?.services || [];
  const match = services.find((s) => s?.name === wantedName && s?.type === 'web');
  if (!match) {
    throw new Error(
      `No web service named "${wantedName}". Set RENDER_SERVICE_ID or create it from render.yaml first.`
    );
  }
  return match.id;
}

const serviceId = await resolveServiceId();
const deploy = await api(`/services/${serviceId}/deploys`, {
  method: 'POST',
  body: JSON.stringify({ clearCache: 'do_not_clear' })
});

console.log(`Deploy queued for service ${serviceId}`);
console.log(`  deploy id : ${deploy?.id}`);
console.log(`  status    : ${deploy?.status}`);
console.log(`  created   : ${deploy?.createdAt}`);
