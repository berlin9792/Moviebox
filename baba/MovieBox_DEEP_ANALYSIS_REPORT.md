# MovieBox APK - Deep Static Analysis Report

**Analysis date:** 2026-12-13
**Target:** `/workspaces/Moviebox/MovieBox.apk`
**Analysis method:** REA Android/JADX static analysis
**Provider:** JADX headless MCP 0.8.0
**APK SHA-256:** `e4c4c87121d1172d009439c7d32856695e0825e11edcc0271cf730bb6c4ebb86`

> Important: This report is based on static APK decompilation. It does not prove runtime behavior, server-side implementation, Firebase server usage, or that every remote API endpoint is currently available.

## 1. Executive Summary

MovieBox is an Android movie-streaming app with a hybrid UI:

- Native Android shell: Jetpack Compose, `MainActivity`, `PlayerActivity`, downloads activity/service.
- Main content UI: remote web application loaded inside Android `WebView`.
- Native-to-Web bridge: `DekhoHatkeBridge`, exposed to JavaScript as `DekhoHatkeBridge`.
- Native stream backend client: custom HTTP API on `https://dekhodev.dekhohatke.store`.
- Native player: Media3/ExoPlayer for stream playback.
- Local storage: Room database for download/watch history and SharedPreferences for user identity.

The APK does **not** contain a Firebase SDK class or Firebase configuration strings. Therefore, the static evidence supports a custom HTTP backend, not direct Firebase usage from the APK. Firebase may still exist on the remote web page or server side, but that cannot be established from this APK alone.

## 2. APK Identity and Manifest

- Package: `com.aistudio.dekhohatke.vqrkzm`
- Version: `1.0.0`
- Version code: `2`
- Minimum SDK: `24`
- Target SDK: `36`
- Parsed DEX classes: `19,546`
- Resources: `398`
- Application class: `com.example.DekhoHatkeApplication`
- Launcher activity: `com.example.MainActivity`
- Build type: `release`
- Base URL: `https://dekhodev.dekhohatke.store`

Main components:

- `MainActivity`: exported launcher, loads the WebView UI.
- `PlayerActivity`: not exported, opens the native player.
- `DownloadsActivity`: not exported.
- `DownloadService`: not exported, foreground service type `dataSync`.
- `androidx.startup.InitializationProvider`: not exported.

Requested permissions include Internet, network state, foreground service, notifications, wake lock, and legacy external storage write for SDK <=28.

Manifest observation:

- `android:usesCleartextTraffic="true"` is set.
- `android:allowBackup="true"` is set.
- The actual compiled base URL is HTTPS.

Evidence: [package.json](package.json), evidence ID `ev_d3e69f7b2f820194dac603e1ed2da139013920d5243bb256a3fa14e24051adf6`.

## 3. Startup and Dependency Wiring

`DekhoHatkeApplication.onCreate()` constructs the application services:

1. `UserIdentityStore`
2. `DekhoApiClient`
3. `DirectStreamResolver`
4. Room `AppDatabase`
5. `DekhoStorageManager`
6. `DownloadRepository`

The app then starts an application coroutine scope.

This means the custom API client and stream resolver are single application-level dependencies shared by the WebView bridge and native player.

Evidence: [DekhoHatkeApplication.json](DekhoHatkeApplication.json), [DekhoHatkeApplication_onCreate.json](DekhoHatkeApplication_onCreate.json).

## 4. Main UI Flow

### 4.1 MainActivity

`MainActivity.onCreate()`:

1. Enables edge-to-edge dark system bars.
2. Creates `DekhoHatkeBridge`.
3. Requests notification permission.
4. Starts observing player/download events.
5. Registers back-press handling.
6. Sets Compose content.

The Compose UI is a vertical layout containing:

- `WebViewScreen` (takes most of the screen)
- `DekhoBottomBar` with tabs:
  - `home`
  - `explore`
  - `downloads`
  - `me`

The active WebView page state controls the selected bottom tab.

Evidence: [MainActivity_onCreate.json](MainActivity_onCreate.json), [MainActivity_onCreate_lambda1_0.json](MainActivity_onCreate_lambda1_0.json), evidence ID `ev_fc2331fd699859262d57aee1e671768e64eba2a17153d17a620c03da7e196ad1`.

### 4.2 WebView Screen

The app loads:

```text
https://dekhodev.dekhohatke.store/?app=android&nativeNav=1
```

The WebView settings include:

- JavaScript enabled
- DOM storage enabled
- Database enabled
- File access disabled
- Content access enabled
- Third-party cookies accepted
- User agent suffix: `DekhoHatkeAndroid/1.0`
- Mixed-content compatibility mode
- Zoom disabled

The app adds the JavaScript interface:

```text
JavaScript object name: DekhoHatkeBridge
Java object: com.example.bridge.DekhoHatkeBridge
```

The remote web application can call native methods through this bridge.

Evidence: [WebViewScreenKt_lambda14_0_0.json](WebViewScreenKt_lambda14_0_0.json), evidence ID `ev_681884e56de2f9076f890260c19ee78e5895112855cd8e6f717d76c159df352e`.

### 4.3 Web-to-Native Bridge

The bridge exposes methods including:

- `onPageStateChanged(stateJson)`
- `fetchStreamsNative(requestJson)`
- `playVideo(payloadJson)`
- `startDownload(payloadJson)`
- `getDownloadsJson()`
- `openDownloadsActivity()`
- `startVoiceSearch()`
- `showToast(message)`
- `shareContent(title, text, url)`
- `openExploreFilters()`
- `navigateToHome()`
- `navigateToMe()`

`onPageStateChanged()` parses:

- `canGoBack`
- `activeView`
- `title`

It updates the native Compose page state. The native UI then selects the corresponding bottom tab.

`playVideo()` parses a native player payload and starts `PlayerActivity`.

`startDownload()` parses a download payload and sends it to `DownloadRepository`.

Evidence: [DekhoHatkeBridge.json](DekhoHatkeBridge.json), evidence ID `ev_c45f6b2eef2f2b0b0fbaa6569f9035ef7d868f1582c8a1a5360266c212c9eb3b`.

## 5. Custom Backend API

The compiled API base URL is:

```text
https://dekhodev.dekhohatke.store
```

The app uses the following static endpoints:

| Purpose | Method | Endpoint |
|---|---|---|
| Resolver configuration | GET | `/api/resolver-config` |
| Movie/detail information | GET | `/api/detail` |
| Subtitle list | GET | `/api/subtitles` |
| Stream/play options | POST | `/api/play` |

### 5.1 `/api/detail`

Request:

```text
GET /api/detail?subjectId=<encoded>&detailPath=<encoded>
```

Response fields read by the app:

- `item.subjectId`
- `item.detailPath`
- `item.title`
- `item.posterUrl` or `item.cover`
- `item.backdropUrl`
- `item.description`
- `item.subjectType`
- `seasons`
- `dubs`

Evidence: [DekhoApiClient_getDetail2_invokeSuspend.json](DekhoApiClient_getDetail2_invokeSuspend.json), evidence ID `ev_f12c55106bd601e752da31b9cd8fae13eb907b82fd9edeaa8987d187afe3695a`.

### 5.2 `/api/subtitles`

Request:

```text
GET /api/subtitles?subjectId=<encoded>&detailPath=<encoded>&se=<season>&ep=<episode>
```

The app accepts subtitle arrays from:

- `subtitles`
- `captions`
- `items`

Evidence: [DekhoApiClient_getSubtitles2_invokeSuspend.json](DekhoApiClient_getSubtitles2_invokeSuspend.json), evidence ID `ev_17d2c0a96faf53bd052dcf7af8fc957a091b53f839ad173b2db6bf3f936f66ac`.

### 5.3 `/api/play`

Request JSON:

```json
{
  "subjectId": "...",
  "detailPath": "...",
  "se": 1,
  "ep": 1
}
```

Headers:

- `Content-Type: application/json`
- Standard identity headers added by the API client

Response:

```json
{
  "options": []
}
```

The app parses `options` into `StreamOption` objects.

Evidence: [DekhoApiClient_postPlay2_invokeSuspend.json](DekhoApiClient_postPlay2_invokeSuspend.json), evidence ID `ev_369322e6d4c295a5f33307ece15f349657a26ad5d5f143c135ad69f843bc70d0`.

## 6. API Identity and Headers

The app creates a random UUID `X-User-Aid` on first launch and stores it in SharedPreferences.

The API client sends:

- `Accept: application/json`
- `X-User-Lang`
- `X-User-Aid`
- `X-User-Token` when available

If the server returns `X-User-Token`, the app stores it for future requests.

OkHttp timeouts:

- Connect: 8 seconds
- Read: 15 seconds
- Write: 15 seconds

The API client follows redirects and SSL redirects.

Evidence: [DekhoApiClient_init.json](DekhoApiClient_init.json), [UserIdentityStore_getUserAid.json](UserIdentityStore_getUserAid.json).

## 7. Direct Stream Resolver

The app does not always use `/api/play` directly. It first fetches `/api/resolver-config`, then uses dynamic host configuration.

### 7.1 Resolver config

`ResolverConfig` fields:

- `hosts`
- `playPath`
- `subtitlePaths`
- `commonHeaders`
- `playQueryStatic`
- `userAgent`
- `cookieTemplate`
- `defaultGuestToken`
- `tokenRefresh`
- `version`

`ResolverHostConfig` fields:

- `base`
- `refererTemplate`
- `sendOriginHeader`
- `streamOrigin`

The resolver caches config for 5 minutes (`300000 ms`) using a mutex. A forced refresh is supported.

Evidence: [DirectStreamResolver_getResolverConfig2_invokeSuspend.json](DirectStreamResolver_getResolverConfig2_invokeSuspend.json), evidence ID `ev_736a11589c433d5e4e775264e782fc6d493884f20f66093712f3c931bce3a418`.

### 7.2 Dynamic stream request

For each resolver host, the app:

1. Uses `host.base + config.playPath`.
2. Adds query parameters:
   - `subjectId`
   - `se`
   - `ep`
   - `detailPath`
   - static query parameters from `playQueryStatic`
3. Builds a Referer from `refererTemplate`.
4. Adds common headers.
5. Adds:
   - `User-Agent`
   - `Referer`
   - `Origin` if configured
   - `x-request-lang`
   - `x-u-aid`
   - `Authorization: Bearer <token>` if available
   - Cookie template when configured
6. Executes the request using a separate OkHttp resolver client.
7. Parses stream options.
8. Falls back to the next host when needed.

Evidence: [DirectStreamResolver_trySingleHostForStreams.java](DirectStreamResolver_trySingleHostForStreams.java), [DirectStreamResolver_buildDynamicRequest.java](DirectStreamResolver_buildDynamicRequest.java).

### 7.3 Stream option headers

For playback, the app creates stream headers from:

- `User-Agent`
- `Referer`
- `Origin`
- `Accept: */*`
- `Accept-Language: en-US,en;q=0.9`
- optional sign cookie/header

The stream option can contain:

- `url`
- `directUrl`
- `webUrl`
- `headers`
- `type`
- `height`
- `codec`
- `signCookie`
- `signHeaderKey`

Evidence: [DirectStreamResolver_buildStreamHeaders.java](DirectStreamResolver_buildStreamHeaders.java).

## 8. Native Player Flow

The WebView sends `playVideo(payloadJson)` to the bridge.

The bridge starts `PlayerActivity` with:

```text
extra_player_payload_json
```

`PlayerActivity`:

1. Parses `PlayerLaunchPayload`.
2. Creates `PlayerController`.
3. Loads the payload.
4. Uses Media3/ExoPlayer for playback.
5. Supports:
   - fullscreen
   - picture-in-picture
   - brightness and volume gestures
   - quality selection
   - subtitle selection
   - playback speed
   - sleep timer
   - next/previous episode
   - offline source playback

`PlayerController` contains retry logic for recoverable HTTP codes and supports stream refresh/recovery.

Evidence: [PlayerActivity_onCreate.json](PlayerActivity_onCreate.json), evidence ID `ev_c585922299f019739fda7034d78a9402843410d8d79ac105cc2b86485c6a979c`, [PlayerController.json](PlayerController.json).

## 9. Firebase Conclusion

Static checks performed:

- Searched all three DEX files for `firebase`, `firebaseio`, `firestore`, `googleapis`, `google_app_id`, `project_id`, `database_url`, and `storage_bucket`.
- Searched `resources.arsc`.
- Searched class names for `firebase`.
- Checked the manifest for Firebase metadata.

Result:

- No Firebase SDK class names were found.
- No Firebase configuration strings were found.
- No Firebase manifest metadata was found.
- The APK uses a custom server API at `https://dekhodev.dekhohatke.store`.

Conclusion:

- **Direct Firebase usage from this APK is not established.**
- The APK's native and WebView bridge logic is clearly built around a custom HTTP backend.
- The remote web frontend or server-side backend could use Firebase, but the APK alone cannot prove that.
- The public web frontend was behind a Cloudflare challenge during passive inspection, so remote frontend Firebase usage remains unresolved.

## 10. Security and Architecture Observations

Observed static facts:

- Main launcher activity is exported.
- Player and downloads activities are not exported.
- Download service is not exported.
- WebView enables JavaScript and DOM storage.
- JavaScript interface `DekhoHatkeBridge` is attached.
- Third-party cookies are accepted.
- File access is disabled.
- `usesCleartextTraffic=true` is present, although the compiled API URL is HTTPS.
- `allowBackup=true` is present.
- User aid is generated with `UUID.randomUUID()` and stored locally.
- Server-issued token is stored locally.
- API client headers include user identity values.
- The app has no direct Firebase SDK/config evidence.

These are static observations, not runtime security verdicts.

## 11. Remaining Unknowns

- Remote web frontend source and its Firebase usage.
- Server-side database and authentication implementation.
- Whether Firebase Authentication, Firestore, Realtime Database, or Storage are used by the server.
- Whether `/api/resolver-config` contains dynamic host/token configuration.
- Current availability and response shape of public endpoints.
- Whether remote API endpoints enforce rate limits or authorization.
- Runtime behavior of JavaScript bridge calls.

## 12. Evidence Files

Key generated evidence:

- [package.json](package.json)
- [BuildConfig.json](BuildConfig.json)
- [DekhoApiClient.json](DekhoApiClient.json)
- [DekhoApiClient_init.json](DekhoApiClient_init.json)
- [DekhoApiClient_getResolverConfig2_invokeSuspend.json](DekhoApiClient_getResolverConfig2_invokeSuspend.json)
- [DekhoApiClient_getDetail2_invokeSuspend.json](DekhoApiClient_getDetail2_invokeSuspend.json)
- [DekhoApiClient_getSubtitles2_invokeSuspend.json](DekhoApiClient_getSubtitles2_invokeSuspend.json)
- [DekhoApiClient_postPlay2_invokeSuspend.json](DekhoApiClient_postPlay2_invokeSuspend.json)
- [DirectStreamResolver.json](DirectStreamResolver.json)
- [DirectStreamResolver_resolve2_invokeSuspend.json](DirectStreamResolver_resolve2_invokeSuspend.json)
- [DirectStreamResolver_getResolverConfig2_invokeSuspend.json](DirectStreamResolver_getResolverConfig2_invokeSuspend.json)
- [MainActivity.json](MainActivity.json)
- [MainActivity_onCreate_lambda1_0.json](MainActivity_onCreate_lambda1_0.json)
- [WebViewScreenKt_lambda14_0_0.json](WebViewScreenKt_lambda14_0_0.json)
- [DekhoHatkeBridge.json](DekhoHatkeBridge.json)
- [PlayerActivity_onCreate.json](PlayerActivity_onCreate.json)
- [PlayerController.json](PlayerController.json)
- [UserIdentityStore_getUserAid.json](UserIdentityStore_getUserAid.json)
