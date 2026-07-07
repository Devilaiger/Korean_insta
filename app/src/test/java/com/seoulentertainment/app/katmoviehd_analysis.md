# KatMovieHD Page Flow & Redirect Analysis

This document outlines the step-by-step page mechanics and bypasses required to resolve playable links from `KatMovieHD` based on the user's screenshots and guidance.

---

## Stage 1: Search to Detail Page
1. **Source Page**: Search Results page (e.g., `https://katdrama.net/?q=human%20vapor`).
2. **Action**: Select the desired show card from search results to land on the **Detailed Show Page** (e.g. `https://katdrama.net/human-vapor-2026-s01-hindi`).

---

## Stage 2: Detail Page to Episode List & Links Extraction
1. **Source Page**: Detailed Show Page.
2. **Action**: Ignore the `:DOWNLOAD LINKS:` section (full-season zip files) as the streaming app does not support streaming files inside zip archives.
3. **Execution**: Focus entirely on the **"Single Episodes Link"** section (e.g., `480p x264 Links`, `1080p DD5.1 Single Links`).
4. **Dynamic Episode Pathing (Branching)**: Clicking a quality link dynamically follows one of two routes:
   
   - **Type 1: B64-Bypass Pack Route** (Shortlink Pack)
   - **Type 2: GDFlix Direct Pack Route**

---

### Route Type 1: B64-Bypass Pack Route (Shortlink)
1. **Link Destination**: A shortlink/redirect pack page (e.g. `https://links.kmhd.eu/pack/5040ebb7`).
2. **Pack List**: Parse the list of episode links.
3. **Locked content & B64 Bypass**:
   - Clicking an episode link redirects to: `https://links.kmhd.eu/locked?redirect=L2ZpbGUvSHVtYW5fOGUzMjEwN2Q=`
   - Bypassing the blurred lock screen and dev-tool blockers:
     - The path `/file/Human_8e32107d` is Base64-encoded inside the `redirect` query parameter (`L2ZpbGUvSHVtYW5fOGUzMjEwN2Q=`).
     - Programmatically decode the parameter to build the direct unlocked target page: `https://links.kmhd.eu/file/Human_8e32107d`.
4. **Unlocked Multi-Provider Page**: Lands on a page offering buttons for multiple file hosts.
5. **Multi-Provider Branching Selection**: Parse the buttons and route to their respective resolvers:
   - **Branch A**: GDFlix Resolver
   - **Branch B**: HubCloud Resolver
   - **Branch C**: Send.cm / Send.now Resolver

---

### Route Type 2: GDFlix Direct Pack Route
1. **Link Destination**: Points directly to a GDFlix pack directory page (e.g. `https://new1.gdflix.co/pack/HLP4rOyEtS`).
2. **Pack List**: Scrape the directory table list of episode files.
3. **Unlocked Provider Page**: Clicking an episode file link redirects directly to a standard GDFlix file details page (e.g. `https://new1.gdflix.co/file/nPIQ0zcvbDfkFR1`).
4. **GDFlix-Only Branching**: Since this is already hosted on GDFlix, there are no other host selections. Route directly to:
   - **Branch A**: GDFlix Resolver

---

## Stage 3: Host Provider Resolvers

### Branch A: GDFlix Resolver
We parse the GDFlix file details page for active options:
- **Instant DL [10GBPS]**:
  - Redirects to `fastcdn-dl.pages.dev/?url=...`. We extract the final video URL from the `url` query parameter.
- **Cloud Download [R2]**:
  - Extract the direct play URL from the button's href.
- **Fast Cloud / Zipdisk**:
  - Redirects to `/zfile/...`. We fetch the page and extract the link from the `CLOUD RESUME DOWNLOAD` button (handling any dynamic "Click to load file" latency).
- **GoFile [MULTIUP]**:
  - Redirects to mirror page (`goflix.sbs/en/mirror/...`). We select the **Gofile.io** link (`gofile.io/d/...`) and pass it to a GoFile extractor to fetch the direct playable `.m3u8` stream.
- **Skipped Options**:
  - `Login to DL` (skipped) and `Telegram File` (skipped).

---

### Branch B: HubCloud Resolver (Only applicable to Route Type 1)
On the `hubcloud.cx/drive/...` page:
1. Locate the **`Generate Direct Download Link`** button.
2. Following the link lands us on the links list page (e.g. `https://gamerxyt.com/bgmi/`).
3. Parse the following:
   - **Download [Server : 10gbps]**:
     - Follow the link to find the final `Download Here` button and extract its direct playback video URL.
   - **Download [PixelServer : 2]** (Pixeldrain bypass):
     - The button targets a Pixeldrain viewer URL like `https://pixeldrain.dev/u/fGMQCH9Z`.
     - Bypass loading the page by grabbing the link, and converting `/u/{id}` to `/api/file/{id}` to get the direct video stream URL.
   - **Download From Telegram**: Skipped.

---

### Branch C: Send.cm / Send.now Resolver (Only applicable to Route Type 1)
On the `send.now/...` page:
1. **Verification Bypass**: Solve the Cloudflare Turnstile verification challenge using the app's `WebViewResolver` to land on the player page.
2. **Player Extraction**:
   - Extract the `.m3u8` source URL from the video player.
   - **Important**: Initialize the `ExtractorLink` with the custom header: `"Referer" to "https://send.now/"` and the corresponding `User-Agent` to avoid a `403 Forbidden` response.
