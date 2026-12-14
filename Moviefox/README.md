# Moviefox

Moviefox is an Android WebView APK that loads the Moviefox/Moviebox HTML workflow,
uses native Android stream headers, and plays MP4/DASH/HLS streams with Media3/ExoPlayer.

## Build locally

```bash
cd Moviefox
./gradlew :app:assembleDebug
```

The APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

The workflow `.github/workflows/build-moviefox-apk.yml` builds the debug APK on:

- pushes to `main` that change `Moviefox/**`
- manual `workflow_dispatch`

The APK is uploaded as a GitHub Actions artifact.

## Runtime behavior

- `MainActivity` loads the remote HTML application in a configured WebView.
- `MoviefoxBridge` exposes `DekhoHatkeBridge` to JavaScript.
- `fetchStreamsNative()` sends `/api/play` requests with native headers.
- `playVideo()` starts `PlayerActivity`.
- `PlayerActivity` applies stream headers and uses Media3:
  - MP4 -> `ProgressiveMediaSource`
  - DASH -> `DashMediaSource`
  - HLS -> `HlsMediaSource`
- Subtitles are added to the Media3 `MediaItem`.

The app requires network access for the HTML page, API, posters, and media CDN.
