/**
 * Cloudflare Worker — edge caching for content-service and config-service.
 * Routes: content.ehacademy.app/** and config.ehacademy.app/**
 *
 * Deploy: wrangler deploy --name ehacademy-edge
 */
export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);

    // Health check bypass — never cache
    if (url.pathname === '/health') {
      return fetch(request);
    }

    // Only cache GET requests
    if (request.method !== 'GET') {
      return fetch(request);
    }

    const cacheKey = new Request(url.toString(), request);
    const cache    = caches.default;

    // Check cache first
    let response = await cache.match(cacheKey);
    if (response) {
      const headers = new Headers(response.headers);
      headers.set('CF-Cache-Status', 'HIT');
      return new Response(response.body, { status: response.status, headers });
    }

    // Cache miss — fetch from origin
    response = await fetch(request);

    if (response.ok) {
      const headers = new Headers(response.headers);
      // content-service assets: cache for 1 hour at edge, 24h in browser
      if (url.hostname.startsWith('content.')) {
        headers.set('Cache-Control', 'public, max-age=86400, s-maxage=3600');
      }
      // config-service: cache for 60s (remote config changes take effect within 1 min)
      if (url.hostname.startsWith('config.')) {
        headers.set('Cache-Control', 'public, max-age=60, s-maxage=60');
      }
      // Security headers
      headers.set('X-Content-Type-Options', 'nosniff');
      headers.set('X-Frame-Options', 'DENY');

      const cachedResponse = new Response(response.body, { status: response.status, headers });
      ctx.waitUntil(cache.put(cacheKey, cachedResponse.clone()));
      return cachedResponse;
    }

    return response;
  }
};
