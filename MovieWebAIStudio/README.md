# MovieWeb AI Studio

A static, AI Studio-compatible copy of the reverse-engineered MovieWeb frontend.

## Run in AI Studio

Upload this folder or its ZIP to AI Studio's web app builder, then run:

```bash
npm install
npm run dev
```

The app embeds captured API responses in `public/api-fallback.js`. It does not call `https://dekhodev.dekhohatke.store`, does not require `server.js`, and does not need a backend or API proxy.

## Preview behavior

- Home, search, filter, detail, and catalog UI load from captured JSON.
- The captured `/api/play` response includes valid MP4 and DASH stream URLs.
- The MP4 stream is the most reliable browser playback option.
- Captured stream URLs can expire; a live backend should replace them for production.
- Media and poster CDNs are external and require network access.

## Files

- `index.html`: application HTML
- `css/styles.css`: application CSS
- `js/app.js`: application controller
- `public/api-fallback.js`: browser API fallback interceptor
- `public/api-fallback.js`: embedded captured API responses and direct stream URLs
- `package.json`: Vite project configuration

The original `MovieWeb` project remains unchanged.
