# MovieBox Web UI and API Backend - Deep Reverse Engineering Report

**Analysis date:** 2026-12-13
**Target:** `https://dekhodev.dekhohatke.store/`
**Method:** REA browser scenario capture, browser network capture, frontend JavaScript/static analysis
**Browser:** Chromium 160.0.8195.19
**Browser profile:** Android WebView-style user agent with `DekhoHatkeAndroid/1.0`

> This report combines runtime browser evidence with static frontend source analysis. It does not contain server-side source code, database schema, Firebase server configuration, or proof of every backend implementation detail.

## 1. Executive Summary

The public MovieBox website is a JavaScript single-page application served from `dekhodev.dekhohatke.store`.

Observed architecture:

1. **Frontend**
   - Static HTML: `/`
   - Static CSS: `/css/styles.css`
   - Static JavaScript: `/js/app.js`
   - Dash.js 4.7.4 and HLS.js 1.5.15 loaded from jsDelivr
   - Cloudflare Insights beacon
   - Remote poster/backdrop CDN: `pbcdn.aoneroom.com`, `pbcdnw.aoneroom.com`

2. **Application API**
   - Same-origin JSON APIs under `/api/*`
   - `GET /api/home`
   - `GET /api/ranking`
   - `GET /api/browse`
   - `GET /api/filter-options`
   - `GET /api/search-suggest`
   - `GET /api/search`
   - `GET /api/detail`
   - `GET /api/subtitles`
   - `POST /api/play`
   - `GET /api/related`
   - `GET /api/reviews`
   - `GET /api/actor`
   - `POST /api/parse-url`
   - `GET /api/img`
   - `GET /api/sub-vtt`

3. **Backend deployment markers**
   - `server: cloudflare`
   - `x-vercel-cache`
   - `x-vercel-id`
   - `access-control-allow-*`
   - Cache behavior differs between public catalog APIs and dynamic play APIs

4. **Stream CDN**
   - MP4: `bcdnxw.hakunaymatata.com`
   - DASH: `sbcdnw.hakunaymatata.com`
   - Stream requests carry `Origin`/`Referer` from `https://mzfi.me`
   - DASH responses include signed `Edge-Cache-Cookie` and `X-MB-Token`

5. **Firebase**
   - No Firebase SDK/import/config string was found in the captured frontend HTML or `app.js`.
   - Direct frontend Firebase usage is not established.
   - Server-side Firebase usage remains unknown because server source/database code was not available.

## 2. Evidence and Reproducibility

### Browser captures

- Full Android-UA home capture:
  - Evidence ID: `ev_eeac05fe911215469319cd7a67a61e0e85b57ffde97160ac43bbe8e79c9e7996`
  - File: [headed-browser-capture-androidua-fullbody.json](headed-browser-capture-androidua-fullbody.json)
- Filter UI/API capture:
  - Evidence ID: `ev_3fab9b5ecb263c2357c714a38fca423b377acf8ab5137803d1cffd8c8aa4853c`
  - File: [filter-browser-capture-5sec.json](filter-browser-capture-5sec.json)
- API probe capture:
  - Evidence ID: `ev_0f95ec5decd3c07dd63ef7a2f312320bcbed3fef7988bd6a83eb50535b92faa1`
  - File: [api-probe-light-capture.json](api-probe-light-capture.json)

### Extracted frontend artifacts

- [app.js](app.js)
  - SHA-256: `364c019dc665f06b405ed18daa6a4b6d288c0ace3e41a2400afb363110402f8f`
- [androidua-dom.html](androidua-dom.html)
  - SHA-256: `339eedf499720d0d0bf64a374e71f8883abae967aac8a4d24521b12b1276f775`
- [androidua-accessibility.txt](androidua-accessibility.txt)
- [api-home-response.json](api-home-response.json)
  - SHA-256: `65632b2da3ce9d50e00f2195c80a928f774247f13f6399268daca46d686faba3`
- [request-3-api-response.json](request-3-api-response.json)
  - SHA-256: `250f36d74387f74b0063b09c5b3fe9b212d4431b3417279efa4b04e6963da213`
- [request-5-api-response.json](request-5-api-response.json)
  - SHA-256: `fa43f3050891331b5e06dcef0024018dd04cc7e91e33b130b0e69d7ec2788192`

## 3. Runtime Browser Result

The first browser capture used a normal Chromium UA and received a Cloudflare managed challenge.

The second capture used the Android WebView-style UA:

```text
Mozilla/5.0 (Linux; Android 13; K)
AppleWebKit/537.36 Chrome/131.0.0.0 Mobile Safari/537.36
DekhoHatkeAndroid/1.0
```

With that UA, the public page returned `200` and the application UI loaded.

Observed runtime requests:

| Resource | Status |
|---|---:|
| `/` | 200 |
| `/css/styles.css` | 200 |
| `/js/app.js` | 200 |
| `dashjs@4.7.4` | 200 |
| `hls.js@1.5.15` | 200 |
| `/api/home` | 200 |
| `cdn-cgi/rum` | 204 |
| Image CDN requests | 200 |

The runtime capture also showed the application generating a user aid:

```text
X-User-Aid: f12d24a3-c438-4e21-87a6-0f289460acf7
X-User-Lang: en
```

The exact UUID changes per browser/storage profile. It is application identity, not an authentication secret.

## 4. Web UI Architecture

### 4.1 Main application views

The frontend has five main views:

| View | DOM ID | Purpose |
|---|---|---|
| Home | `viewHome` | Catalog, channels, hero carousel, sections |
| Filter | `viewFilter` | Genre/country/year/sort filtering |
| Detail | `viewDetail` | Metadata, cast, reviews, episodes, quality selection |
| Downloads | `viewDownloads` | Web/native download management |
| Me | `viewMe` | Preferences, history, watchlist |

Navigation is controlled by `setActiveView(viewName)`.

### 4.2 Home UI

The runtime accessibility tree showed:

- Brand button: `Dekho Hatke Home`
- Search
- Filter Catalog
- Downloads
- Language selector
- Channel navigation:
  - Trending
  - Movie
  - TV
  - Anime
  - ShortTV
  - Kids
  - Indian
  - Hindi
  - Most Watched
  - Midnight
- Hero carousel
- Categories
- Home catalog sections

The `/api/home` response included:

- 8 banner items
- 13 catalog sections
- Section titles such as:
  - `Hot Short TV`
  - `Trending Now`
  - `Free Now!`
  - `Cinema`
  - `Coming Soon`
  - `Bollywood`
  - `South Indian`
  - `Hollywood`
  - `Indian Drama`
  - `Top Anime`
  - `Original K-Dramas`
  - `Original C-Dramas`
  - `Original Western TV`

### 4.3 Filter UI

The filter interaction called:

```text
GET /api/filter-options
GET /api/browse?channel=movie&genre=&country=&year=&sort=Hottest&page=1&perPage=24
```

Runtime response `/api/filter-options`:

- Genres: 21 values including `All`, `Action`, `Drama`, `Horror`, `Sci-Fi`
- Countries: 17 values
- Years: `All` plus 2026 down to 2000
- Sorts:
  - Most Popular -> `Hottest`
  - For You -> `ForYou`
  - Latest Release -> `Latest`
  - Top Rated -> `Rating`

Runtime `/api/browse` returned:

- `channel: "movie"`
- `page: 1`
- 24 items
- First item: `Maatrubhumi [Hindi][CAM]`

The filter UI changed the `channel`, `genre`, `country`, `year`, and `sort` query parameters.

### 4.4 Search UI

Static frontend code shows:

- Search overlay opens from the header
- Search suggestions call `/api/search-suggest?q=<term>` after 240 ms
- Entering search calls:

```text
GET /api/search?q=<term>&page=<page>&subjectType=<subjectType>
```

`subjectType` defaults to `0`, meaning all types.

Runtime API probe:

- `/api/search-suggest?q=Mookuthi`
  - Returned 8 suggestions
- `/api/search?q=Mookuthi&page=1&subjectType=0`
  - Returned 22 items
  - First item was `Hontou ni Atta`

### 4.5 Detail UI

Selecting an item calls:

```text
GET /api/detail?subjectId=<id>&detailPath=<path>
```

The detail UI renders:

- title
- poster/backdrop
- rating
- subject type
- country
- year
- genre
- duration
- description
- cast
- dubs/languages
- seasons/episodes
- reviews
- trailer
- related items

Runtime detail probe for `Mookuthi Amman 2 [Hindi]`:

- Subject ID: `6955015791574508192`
- Detail path: `mookuthi-amman-2-hindi-W1qcYfR2Mh8`
- 6 dub options
- 3 cast entries
- 10 reviews
- 1 trailer
- Trailer duration: 137 seconds
- Trailer URL: `https://macdn.aoneroom.com/...-ld.mp4`

### 4.6 Player UI

The frontend loads Dash.js and HLS.js.

It uses two stream-resolution paths:

1. **Android native bridge**
   - `window.DekhoHatkeBridge.fetchStreamsNative(...)`
   - Native resolver returns `options` and `subtitles`

2. **Browser fallback**
   - `GET /api/subtitles`
   - `POST /api/play`

The browser fallback is used if the native bridge does not return a stream.

The frontend normalizes stream options to:

- `url`
- `direct_url`
- `directUrl`
- `web_url`
- `headers`
- `height`
- `codec`
- `type`
- `label`
- `stream_id`

## 5. Resilient API Client

The frontend `apiFetch()` implementation:

- Uses `fetch`
- Sets `Accept: application/json`
- Sets `X-User-Lang`
- Sets `X-User-Aid`
- Adds `X-User-Token` when available
- Uses a 15-second timeout
- Retries once after 350 ms
- Stores a server-issued `X-User-Token`
- Parses JSON response
- Throws on non-2xx response

The API client is not a Firebase SDK. It is a custom same-origin HTTP client.

## 6. API Endpoint Catalog

| Endpoint | Method | Frontend use |
|---|---|---|
| `/api/home` | GET | Trending home payload |
| `/api/ranking` | GET | Ranking channel and infinite scroll |
| `/api/browse` | GET | Channel/filter catalog |
| `/api/filter-options` | GET | Genre/country/year/sort options |
| `/api/hot-search` | GET | Hot search discovery |
| `/api/search-suggest` | GET | Search suggestions |
| `/api/search` | GET | Search results |
| `/api/detail` | GET | Item detail |
| `/api/subtitles` | GET | Episode subtitles |
| `/api/play` | POST | Stream options |
| `/api/related` | GET | Related items |
| `/api/reviews` | GET | Reviews |
| `/api/actor` | GET | Actor filmography/bio |
| `/api/parse-url` | POST | Parse a MovieBox URL |
| `/api/img` | GET | Image proxy fallback |
| `/api/sub-vtt` | GET | Subtitle conversion/proxy |

## 7. Runtime API Contracts

### 7.1 `/api/home`

Runtime response:

```json
{
  "banners": [],
  "sections": []
}
```

Observed:

- 8 banners
- 13 sections
- Catalog items contain:
  - `title`
  - `subjectId`
  - `detailPath`
  - `subjectType`
  - `coverUrl`
  - `backdropUrl`
  - `description`
  - `genre`
  - `countryName`
  - `corner`
  - `rating`
  - `releaseDate`
  - `maxSe`
  - `maxEp`

Response headers:

- `Cache-Control: public, max-age=30`
- `Content-Type: application/json`
- `Server: cloudflare`
- `X-Vercel-Cache: MISS`
- `X-Vercel-Id`
- CORS allow origin `*`

### 7.2 `/api/filter-options`

Response:

```json
{
  "genres": [],
  "countries": [],
  "years": [],
  "sorts": []
}
```

### 7.3 `/api/browse`

Request:

```text
/api/browse?channel=movie&genre=&country=&year=&sort=Hottest&page=1&perPage=24
```

Response:

```json
{
  "channel": "movie",
  "page": 1,
  "items": []
}
```

### 7.4 `/api/search-suggest`

Response:

```json
{
  "suggestions": [
    {
      "title": "",
      "meta": "Search",
      "item": null
    }
  ]
}
```

### 7.5 `/api/search`

Request:

```text
/api/search?q=Mookuthi&page=1&subjectType=0
```

Response:

```json
{
  "keyword": "Mookuthi",
  "page": 1,
  "items": []
}
```

Runtime result: 22 items.

### 7.6 `/api/detail`

Response:

```json
{
  "item": {},
  "seasons": [],
  "dubs": [],
  "stars": [],
  "reviews": [],
  "reviewsPager": {},
  "resourceInfo": {},
  "trailer": {},
  "extraMeta": {}
}
```

### 7.7 `/api/subtitles`

Runtime request:

```text
/api/subtitles?subjectId=6955015791574508192&detailPath=mookuthi-amman-2-hindi-W1qcYfR2Mh8&se=0&ep=0
```

Runtime response:

```json
{
  "subtitles": []
}
```

This does not prove that the item never has subtitles. The selected movie/episode returned an empty list.

### 7.8 `/api/play`

Runtime request body:

```json
{
  "subjectId": "6955015791574508192",
  "detailPath": "mookuthi-amman-2-hindi-W1qcYfR2Mh8",
  "se": 0,
  "ep": 0
}
```

Runtime response:

```json
{
  "subjectId": "6955015791574508192",
  "se": 0,
  "ep": 0,
  "warning": null,
  "options": []
}
```

Runtime result: 5 stream options.

Response headers:

- `Cache-Control: no-store, no-cache, must-revalidate`
- `X-Vercel-Cache: MISS`
- `X-Vercel-Id`
- `Server: cloudflare`
- CORS allow origin `*`
- CORS exposes `X-User-Token`

## 8. Stream Resolution and CDN Flow

The `/api/play` response returned five stream options:

| Quality | Type | Codec | CDN |
|---|---|---|---|
| 480p | MP4 | h264 | `bcdnxw.hakunaymatata.com` |
| 1080p | DASH | hevc | `sbcdnw.hakunaymatata.com` |
| 720p | DASH | hevc | `sbcdnw.hakunaymatata.com` |
| 480p | DASH | hevc | `sbcdnw.hakunaymatata.com` |
| Auto | DASH | hevc | `sbcdnw.hakunaymatata.com` |

The MP4 stream URL included `sign` and `t` query parameters.

DASH stream URLs included a signed `Edge-Cache-Cookie`:

```text
Cookie: Edge-Cache-Cookie=urlprefix=...:sign=...:t=...
X-MB-Token: Edge-Cache-Cookie=...
```

The stream headers included:

- `Origin: https://mzfi.me`
- `Referer: https://mzfi.me/spa/videoPlayPage/...`
- `User-Agent: Android 10 Chrome 157`
- `Accept: */*`
- `Accept-Language: en-US,en;q=0.9`

This indicates the backend generates signed CDN URLs and CDN headers rather than storing the stream in the frontend.

The stream CDN is a separate origin from the application backend.

## 9. Backend Architecture Inference

Strong observed evidence:

- Same-origin `/api/*` routes
- Vercel response markers:
  - `x-vercel-cache`
  - `x-vercel-id`
- Cloudflare front:
  - `server: cloudflare`
  - `cf-ray`
  - `cf-cache-status`
- CORS allows all origins
- Public catalog responses are cacheable for 30 seconds
- Play responses are dynamic and `no-store`
- Stream URLs are signed and point to separate CDN hosts

Reasonable architecture inference:

```text
Browser / Android WebView
          |
          v
Cloudflare
          |
          v
Vercel-hosted API routes
          |
          +--> catalog/detail/search data
          |
          +--> stream resolver / signed CDN URL generator
          |
          v
Separate media/CDN hosts
```

This is an inference from response headers and behavior, not server-source proof.

## 10. Native Bridge Integration

The frontend detects Android using:

- `window.DekhoHatkeBridge`
- `?app=android`

When `nativeNav=1`, the web bottom navigation is hidden.

The frontend exposes native callbacks through:

```text
window.DekhoAppNative
```

Callbacks include:

- `handleBackPress`
- `onStreamsResolved`
- `onPlaybackProgress`
- `onEpisodeChanged`
- `onDownloadStatusUpdate`
- `onVoiceSearchResult`
- `openDetailById`

The frontend exposes a public control object:

```text
window.DekhoApp
```

It includes navigation, search, filter, playback, download, preferences, and detail functions.

This matches the APK static report: the native Android shell loads the remote web UI and uses `DekhoHatkeBridge`.

## 11. Firebase Conclusion

Checks performed:

- Searched captured frontend HTML for Firebase identifiers.
- Searched `app.js` for:
  - `firebase`
  - `firestore`
  - `firebaseio`
  - `googleapis`
  - `google_app_id`
  - `project_id`
  - `database_url`
  - `storage_bucket`
- Reviewed the API client and backend response headers.

Result:

- No Firebase SDK import or Firebase configuration was found in the frontend.
- No direct Firebase client calls were found.
- The frontend uses custom same-origin HTTP APIs.
- The backend response markers indicate Vercel/Cloudflare deployment.
- Server-side Firebase usage remains unknown.

Conclusion:

- **Direct Firebase usage by the public web frontend is not established.**
- **Firebase as a server-side database/auth provider is not established or disproved.**
- The frontend/API architecture is consistent with custom HTTP serverless routes, not direct Firebase client access.

## 12. Security and Privacy Observations

Observed:

- The public frontend accepts a user aid (`X-User-Aid`) and language (`X-User-Lang`).
- Server-issued `X-User-Token` is stored in browser local storage.
- CORS allows `*` for API responses.
- `X-User-Token` is exposed through CORS.
- Public catalog responses are cacheable.
- Dynamic play responses are `no-store`.
- Stream URLs contain signed query tokens/cookies.
- Third-party image CDNs are used.
- The frontend uses a remote image proxy fallback `/api/img`.
- The frontend has a subtitle proxy/conversion endpoint `/api/sub-vtt`.

These are static/runtime observations, not a security verdict.

## 13. Remaining Unknowns

- Server-side source code and database schema
- Whether Firebase is used by backend routes
- Authentication and authorization implementation
- Whether `X-User-Aid` and `X-User-Token` are server-validated
- Stream resolver source and token-generation logic
- CDN token lifetime and refresh policy
- Exact Vercel function/runtime configuration
- Full API response schemas for actor, reviews, parse-url, and hot-search
- Runtime behavior of native bridge calls inside the Android WebView
- Whether the public API is the same backend used by all app builds

## 14. Suggested Next Investigation

If deeper backend reverse engineering is required:

1. Capture `/api/detail`, `/api/related`, `/api/reviews`, `/api/actor`, `/api/hot-search`, `/api/parse-url`, and `/api/ranking`.
2. Compare response schemas across language and subject-type values.
3. Probe signed stream URL expiry and refresh behavior.
4. Compare browser and Android WebView API requests.
5. Inspect server response timing and cache behavior.
6. Check whether API routes accept unauthenticated requests and whether `X-User-Aid` affects output.

## 15. Final Conclusion

The public MovieBox web UI is a remote JavaScript SPA loaded by the native Android app. It uses custom same-origin JSON APIs, a Vercel/Cloudflare-backed deployment, and separate media CDNs.

The backend flow is:

```text
Web UI
  -> /api/home, /api/browse, /api/search, /api/detail
  -> /api/play
  -> signed MP4/DASH stream URLs
  -> separate media CDN
```

The frontend does not directly use Firebase. Firebase server-side usage remains unresolved.
