# Cloudflare Worker Deployment & Mapping Plan

This document outlines the design and deployment strategy to transition the local development server to a live, production-grade Cloudflare environment. This will eliminate compile-time local IP address auto-detection ("cheap tricks") and provide a uniform, reliable API endpoint that works across all developer and physical testing devices without network restrictions.

---

## 1. Cloudflare Workers Production Deployment

Instead of launching the wrangler server locally and attempting to route traffic from a physical device on the same local network, the backend API should be deployed directly to Cloudflare's global edge network.

### Steps:
1. **Configure Environment Variables**:
   Set secrets in Cloudflare dashboard or via wrangler command line:
   ```bash
   wrangler secret put MONGODB_APP_ID
   wrangler secret put MONGODB_API_KEY
   wrangler secret put CLOUDINARY_CLOUD_NAME
   wrangler secret put CLOUDINARY_API_KEY
   wrangler secret put CLOUDINARY_API_SECRET
   ```
2. **Deploy via Wrangler**:
   Run the deployment command:
   ```bash
   wrangler deploy
   ```
3. **Map Custom Domains / Routes**:
   Map the worker to a stable subdomain of a custom domain (e.g. `api.seoulentertainments.com` or a persistent dev subdomain like `dev-api.seoulentertainments.workers.dev`).

---

## 2. Stable Staging/Testing Tunnels (Local to Edge Routing)

During active local development of the Cloudflare Worker, we can expose the local dev server securely using **Cloudflare Tunnels (Quick Tunnels)** or **ngrok** to provide a persistent, HTTPS public URL.

### Steps:
1. **Start Local Dev Server**:
   ```bash
   npx wrangler dev --port 8787
   ```
2. **Expose Tunnel**:
   Expose the local server on port 8787 to a secure public tunnel:
   ```bash
   cloudflared tunnel --url http://localhost:8787
   ```
3. **Client Configuration**:
   Use the generated tunnel URL (e.g. `https://some-subdomain.trycloudflare.com`) as the backend URL. This URL is completely accessible from cellular networks and external Wi-Fi networks alike.
