# JOSEN content service (`render/`)

A small Render-hosted service that keeps the **josen landing page catalogue fresh**.
It reads the same kisskh JSON endpoints that the in-app extensions use
(`Server_for_Korean_insta/KisskhProvider`, `Server_for_Korean_insta/KissKH`),
keeps a snapshot for **24 hours**, and serves it as JSON to the Cloudflare
Worker that renders <https://seoulentertainment.biz>.

Only catalogue metadata is read - title, artwork, episode count and the public
detail link. No stream, subtitle or decryption endpoint is called.

## Layout

```
render/
├── server.js          # zero-dependency HTTP server + CORS + cache headers
├── src/kisskh.js      # kisskh API client (list / search / detail)
├── src/catalog.js     # shelf definitions + payload builder
├── src/store.js       # 24h snapshot store (memory + optional disk mirror)
├── scripts/deploy.mjs # Render REST API deploy trigger (CI friendly)
└── .env.example       # configuration reference

render.yaml            # Render blueprint - lives in the repository root
                       # (Render only reads a blueprint from the root) and
                       # points at this folder with rootDir: render
```

## Endpoints

| Route              | Purpose                                              |
| ------------------ | ---------------------------------------------------- |
| `GET /api/health`  | service status, snapshot age, last error             |
| `GET /api/catalog` | full payload: `shelves` + `carousel`                |
| `GET /api/carousel`| carousel items only                                  |
| `GET /api/shelf/:key` | one shelf: `popular`, `latest-films`, `latest-series`, `upcoming` |

Shelf keys map onto the anchors that already exist in the landing page markup:

| API key          | landing anchor | kisskh query                                          |
| ---------------- | -------------- | ----------------------------------------------------- |
| `popular`       | `#popular`     | `type=2&sub=0&country=2&status=0&order=1` (movies)    |
| `latest-films`  | `#new-films`   | `type=2&sub=0&country=2&status=0&order=2` (movies)    |
| `latest-series` | `#new-series`  | `type=1&sub=0&country=2&status=0&order=2` (series)    |
| `upcoming`      | `#upcoming`    | `type=0&sub=0&country=0&status=3&order=2` (upcoming)  |
| `carousel`      | hero carousel  | `type=0&sub=0&country=2&status=0&order=2` (K-drama)   |

## Run locally

```bash
cd render
npm start            # http://localhost:10000/api/catalog
```

No dependencies are required - `npm install` only writes a lock file.

## Deploy to Render

The service lives on the `render-service` branch of the repository (the app
branch is kept untouched), so a deploy never mixes the Android app with this
service.

### Option A - blueprint (auto-deploy included)

1. Push the branch that carries `render/` and the root `render.yaml`.
2. In Render: **New -> Blueprint**, pick the repository, apply.
3. Render deploys automatically on every push to the selected branch.

### Option B - the official CLI

```bash
# Windows: download render.exe from https://github.com/render-oss/cli/releases
render login
render workspace set <workspace-id>
render services create \
  --name josen-content --type web_service \
  --repo https://github.com/Devilaiger/Korean_insta --branch render-service \
  --root-directory render --runtime node --plan free --region singapore \
  --build-command "npm install --omit=dev" --start-command "node server.js" \
  --health-check-path /api/health \
  --env-var NODE_VERSION=22.16.0 --env-var CACHE_TTL_HOURS=24 \
  --env-var KISSKH_BASE=https://kisskh.is --auto-deploy true --confirm
```

### Option C - manual service + API key (enables the CI workflow)

```bash
# Render dashboard -> Account Settings -> API Keys
export RENDER_API_KEY=rnd_...
export RENDER_SERVICE_NAME=josen-content      # or RENDER_SERVICE_ID=rnd_...
node render/scripts/deploy.mjs
```

The GitHub workflow `.github/workflows/render-content.yml` runs exactly that
command on every push that touches `render/`. It is a no-op without
`RENDER_API_KEY` (the service auto-deploys on its own), so it never fails a
build; add the key as a repository secret to deploy on demand.

## Wire it into the landing page

The Worker reads one variable:

```toml
# SeoulEntertainmentserver/wrangler.toml
[vars]
CONTENT_API_URL = "https://<your-service>.onrender.com/api/catalog"
```

Then `npm run deploy` inside `SeoulEntertainmentserver/`. The page falls back
to the built-in artwork when the variable is empty or the service is
unreachable, so the site never breaks because of this service.

## Render free-tier notes

* The instance sleeps after ~15 minutes idle. A cold start finds no snapshot
  (the free tier has an ephemeral disk) and crawls again, so the instance is
  kept awake by a cron trigger in the Cloudflare Worker - it calls
  `/api/catalog` every 10 minutes, which counts as traffic and keeps the
  service running.
* `/api/health` answers immediately, the first crawl runs in the background.
* With the instance awake, at most one kisskh crawl per TTL is performed, so
  the upstream sees roughly **6 requests per day** regardless of traffic on the
  site.
