# MovieWeb

This is a separate copy of the reverse-engineered MovieBox web frontend.

## Run

```bash
cd /workspaces/Moviebox/MovieWeb
npm start
```

Open `http://localhost:4173`.

The included Node server serves the static frontend and proxies `/api/*` requests to the original backend using an Android WebView-style user agent. If the upstream returns an error, captured responses for the main UI endpoints are used as a local fallback.

To use another API origin:

```bash
MOVIEWEB_API_ORIGIN=https://example.test npm start
```

## Files

- `index.html`: captured frontend DOM
- `css/styles.css`: current frontend stylesheet
- `js/app.js`: current frontend JavaScript
- `server.js`: static server and API proxy
- `evidence/`: browser captures, API responses, scenarios, and reverse-engineering report

The original `/workspaces/Moviebox/baba` files remain untouched.
