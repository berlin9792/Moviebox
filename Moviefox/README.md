# MovieFox

MovieFox is an Android WebView APK that bundles the `MovieWeb` interface, proxies its
application API calls through the native Android bridge, and plays MP4/DASH/HLS streams
with Media3/ExoPlayer.

## Build locally

Use JDK 17, Android SDK 35, and Python 3.11 on `PATH` for the Chaquopy build.

```bash
cd Moviefox
./gradlew :app:assembleDebug
```

The APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

The workflow `.github/workflows/build-moviefox-apk.yml` builds the debug APK when these
paths change on `main`, or on manual `workflow_dispatch`:

- `Moviefox/**`
- `MovieWeb/**`
- `.github/workflows/build-moviefox-apk.yml`
- manual `workflow_dispatch`

The APK is uploaded as a GitHub Actions artifact.

### Firebase configuration

- Register the Android app in Firebase with package name `com.moviefox.app`.
- Keep `google-services.json` at `app/google-services.json` for local builds. This file
  is git-ignored and must not be committed.
- For GitHub Actions, add a repository Actions secret named
  `MOVIEFOX_GOOGLE_SERVICES_JSON` containing the complete JSON file contents. The
  workflow writes it into the app directory before building.
- Release APK signing uses a PKCS#12 keystore and four repository Actions secrets:
  `MOVIEFOX_RELEASE_KEYSTORE_BASE64`, `MOVIEFOX_RELEASE_STORE_PASSWORD`,
  `MOVIEFOX_RELEASE_KEY_ALIAS`, and `MOVIEFOX_RELEASE_KEY_PASSWORD`. The release
  keystore must remain private and must never be committed. When these secrets are
  configured, Actions also builds and uploads a signed `Moviefox-release-apk`;
  otherwise it builds the debug APK and reports that release signing was skipped.
- Keep the same release keystore and passwords for every future version. Existing
  debug-signed installs must be uninstalled before installing the first release-signed
  APK; later releases signed with this same key can update normally.
- Analytics and Crashlytics initialize with the Firebase app. On Android 13+, notification
  permission is requested after the first-run welcome dialog is accepted.
- Remote Config keys include `maintenance_mode` (Boolean) and
  `maintenance_message` (String). Enabling maintenance blocks the app UI.
- To publish an app update, increment both `versionName` and `versionCode` in
  `app/build.gradle`, build and publish the signed APK as a GitHub Release asset, then
  set `latest_version` to the new `versionName` and `update_url` to that asset's direct
  HTTPS download URL in Firebase Remote Config. Set `update_message` as desired and
  publish the Remote Config changes. The app compares `latest_version` with its installed
  version; a larger version shows the update dialog. For example, installed `1.1.0` only
  gets prompted when `latest_version` is set to something greater, such as `1.2.0`.
  Tapping **Update now** opens the configured GitHub Release URL; Android may ask the
  user to confirm downloading and installing the APK. When `force_update` is `true`, the
  dialog cannot be dismissed, and remains visible if the user returns from the download
  link; it stops appearing once the installed version reaches `latest_version`.
- The app subscribes to the FCM topic `moviefox_maintenance`. Send a notification to
  this topic from Firebase Console to notify users; changing Remote Config alone does
  not send a push notification.
- Movie downloads remain on-device in app-specific storage; Firebase Storage is not used.

## Runtime behavior

- `MainActivity` loads the bundled `MovieWeb` HTML application from `MovieWeb/`.
- The WebView asset loader serves the bundled UI; `/api/*` resource requests and bridge
  API requests are served by a Flask backend embedded in the APK and bound to
  `127.0.0.1`.
- `MoviefoxBridge` exposes `DekhoHatkeBridge` to JavaScript.
- The app does not depend on a user-hosted Node.js or Flask server. Catalog data, posters,
  subtitles, and streams still require MovieBox's upstream API and media servers.
- The bundled bottom navigation routes to Home, Explore, Downloads, and Me.
- `fetchStreamsNative()` sends `/api/play` requests with native headers.
- `playVideo()` starts `PlayerActivity`.
- `PlayerActivity` applies stream headers and uses Media3:
  - MP4 -> `ProgressiveMediaSource`
  - DASH -> `DashMediaSource`
  - HLS -> `HlsMediaSource`
- Player controls keep quality and episode/season selection below the timeline. The
  screen-size icon enters landscape on first tap and cycles display modes on later taps.
  Series automatically continue to the next episode, including the next season when
  available.
- Subtitles are added to the Media3 `MediaItem`.
- Voice search uses the Android speech recognizer and sends the transcript back to the UI.
- Picture-in-picture is available while a stream is playing.
- MP4 downloads are stored in the app's Movies directory and can be played offline.
  The native downloader supports pause, resume/retry, and cancel/remove; resume uses
  HTTP range requests when supported by the media server. Existing DownloadManager
  downloads remain playable and removable, but cannot be paused or resumed in-app.
  DASH/HLS downloads are not supported.

The UI is bundled in the APK. Network access is required for catalog data, posters, and
online playback.
