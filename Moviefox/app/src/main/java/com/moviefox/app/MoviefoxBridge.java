package com.moviefox.app;

import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.media3.common.util.UnstableApi;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@UnstableApi
public final class MoviefoxBridge {
    static final String BRIDGE_NAME = "DekhoHatkeBridge";
    static final String API_ORIGIN = "http://127.0.0.1:8765";
    static final String API_PLAY_URL =
        API_ORIGIN + "/api/play";
    static final String USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; K) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 MoviefoxAndroid/1.0";

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final String TAG = "MoviefoxBridge";

    private final Context context;
    private final WeakReference<MainActivity> activityRef;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final OkHttpClient httpClient = new OkHttpClient.Builder().build();
    private final DownloadManager downloadManager;
    private final SharedPreferences downloadPreferences;
    private WeakReference<WebView> webViewRef;

    MoviefoxBridge(MainActivity activity, WebView webView) {
        this.context = activity.getApplicationContext();
        this.activityRef = new WeakReference<>(activity);
        this.downloadManager =
            (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        this.downloadPreferences =
            context.getSharedPreferences("moviefox_downloads", Context.MODE_PRIVATE);
        webViewRef = new WeakReference<>(webView);
    }

    void attachWebView(WebView webView) {
        webViewRef = new WeakReference<>(webView);
    }

    void detach() {
        activityRef.clear();
        webViewRef.clear();
        executor.shutdownNow();
    }

    @JavascriptInterface
    public void onPageStateChanged(String stateJson) {
        Log.d(TAG, "Page state: " + stateJson);
    }

    @JavascriptInterface
    public void onStartupContentReady() {
        MainActivity activity = activityRef.get();
        if (activity != null && !activity.isFinishing()) {
            activity.runOnUiThread(activity::onStartupContentReady);
        }
    }

    @JavascriptInterface
    public void playVideo(String payloadJson) {
        try {
            new JSONObject(payloadJson);
            Intent intent = new Intent(context, PlayerActivity.class);
            intent.putExtra(PlayerActivity.EXTRA_PAYLOAD_JSON, payloadJson);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception error) {
            Log.e(TAG, "Invalid player payload", error);
            showToast("Unable to open player");
        }
    }

    @JavascriptInterface
    public void fetchStreamsNative(String requestJson) {
        executor.execute(() -> fetchStreams(requestJson));
    }

    @JavascriptInterface
    public void apiRequest(String requestJson) {
        executor.execute(() -> performApiRequest(requestJson));
    }

    private void performApiRequest(String requestJson) {
        String callId = "";
        try {
            JSONObject request = new JSONObject(requestJson);
            callId = request.optString("callId", "");
            String path = request.optString("url", "");
            if (!path.startsWith("/api/") || path.contains("..")) {
                throw new IllegalArgumentException("Only application API routes are allowed");
            }

            String method = request.optString("method", "GET").toUpperCase();
            if (!"GET".equals(method) && !"POST".equals(method)) {
                throw new IllegalArgumentException("Unsupported API method");
            }

            Request.Builder requestBuilder = new Request.Builder()
                .url(API_ORIGIN + path)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT);
            JSONObject headers = request.optJSONObject("headers");
            if (headers != null) {
                JSONArray names = headers.names();
                if (names != null) {
                    for (int i = 0; i < names.length(); i++) {
                        String name = names.optString(i);
                        if (
                            "accept-language".equalsIgnoreCase(name) ||
                            "authorization".equalsIgnoreCase(name) ||
                            "content-type".equalsIgnoreCase(name) ||
                            "x-user-aid".equalsIgnoreCase(name) ||
                            "x-user-lang".equalsIgnoreCase(name) ||
                            "x-user-token".equalsIgnoreCase(name)
                        ) {
                            requestBuilder.header(name, headers.optString(name));
                        }
                    }
                }
            }

            if ("POST".equals(method)) {
                requestBuilder.post(RequestBody.create(request.optString("body", ""), JSON));
            } else {
                requestBuilder.get();
            }

            try (Response response = httpClient.newCall(requestBuilder.build()).execute()) {
                JSONObject result = new JSONObject();
                result.put("status", response.code());
                result.put("body", response.body() == null ? "" : response.body().string());
                result.put("token", response.header("X-User-Token", ""));
                notifyApiResponse(callId, result.toString());
            }
        } catch (Exception error) {
            Log.e(TAG, "Native API request failed", error);
            JSONObject result = new JSONObject();
            try {
                result.put("status", 502);
                result.put("body", new JSONObject().put("error", error.getMessage()).toString());
                result.put("token", "");
            } catch (Exception jsonError) {
                Log.e(TAG, "Unable to serialize API error", jsonError);
            }
            notifyApiResponse(callId, result.toString());
        }
    }

    private void fetchStreams(String requestJson) {
        String callId = "";
        try {
            JSONObject request = new JSONObject(requestJson);
            callId = request.optString("callId", "");
            JSONObject body = new JSONObject();
            body.put("subjectId", request.optString("subjectId"));
            body.put("detailPath", request.optString("detailPath"));
            body.put("se", request.optInt("se", 0));
            body.put("ep", request.optInt("ep", 0));

            Request.Builder requestBuilder = new Request.Builder()
                .url(API_PLAY_URL)
                .post(RequestBody.create(body.toString(), JSON))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("User-Agent", USER_AGENT)
                .header("X-User-Lang", request.optString("lang", "en"))
                .header("X-User-Aid", request.optString("userAid", ""));

            String userToken = request.optString("userToken", "");
            if (!userToken.isEmpty()) {
                requestBuilder.header("X-User-Token", userToken);
            }

            try (Response response = httpClient.newCall(requestBuilder.build()).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    throw new IOException("API play returned HTTP " + response.code());
                }

                JSONObject result = new JSONObject(response.body().string());
                result.put("callId", callId);
                notifyStreamsResolved(callId, result.toString());
            }
        } catch (Exception error) {
            Log.e(TAG, "Native stream request failed", error);
            notifyStreamsResolved(callId, "{}");
            mainHandler.post(() -> showToast("Unable to load streams"));
        }
    }

    private void notifyStreamsResolved(String callId, String payloadJson) {
        String script =
            "window.DekhoAppNative && window.DekhoAppNative.onStreamsResolved(" +
            JSONObject.quote(callId) + "," + JSONObject.quote(payloadJson) + ");";
        mainHandler.post(() -> evaluateJs(script));
    }

    private void notifyApiResponse(String callId, String payloadJson) {
        String script =
            "window.DekhoAppNative && window.DekhoAppNative.onApiResponse(" +
            JSONObject.quote(callId) + "," + JSONObject.quote(payloadJson) + ");";
        mainHandler.post(() -> evaluateJs(script));
    }

    @JavascriptInterface
    public String getDownloadsJson() {
        JSONArray downloads = new JSONArray();
        for (String key : downloadPreferences.getAll().keySet()) {
            try {
                long id = Long.parseLong(key);
                JSONObject metadata = new JSONObject(
                    downloadPreferences.getString(key, "{}")
                );
                DownloadManager.Query query = new DownloadManager.Query().setFilterById(id);
                try (Cursor cursor = downloadManager.query(query)) {
                    if (cursor == null || !cursor.moveToFirst()) {
                        continue;
                    }
                    int status = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                    );
                    long total = cursor.getLong(
                        cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    );
                    long downloaded = cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                            DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR
                        )
                    );
                    String statusLabel = downloadStatusLabel(status);
                    int progress = total > 0
                        ? (int) Math.min(100, downloaded * 100 / total)
                        : (status == DownloadManager.STATUS_SUCCESSFUL ? 100 : 0);

                    JSONObject entry = new JSONObject(metadata.toString());
                    entry.put("downloadId", Long.toString(id));
                    entry.put("managedBy", "system");
                    entry.put("status", statusLabel);
                    entry.put("progress", progress);
                    entry.put("downloadedBytes", downloaded);
                    entry.put("totalBytes", total);
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        Uri localUri = downloadManager.getUriForDownloadedFile(id);
                        entry.put("url", localUri == null ? "" : localUri.toString());
                    } else {
                        entry.put("url", "");
                    }
                    downloads.put(entry);
                }
            } catch (Exception error) {
                Log.e(TAG, "Unable to read a download entry: " + key, error);
            }
        }
        try {
            JSONArray resumableDownloads =
                new JSONArray(MoviefoxDownloadService.getDownloadsJson(context));
            for (int i = 0; i < resumableDownloads.length(); i++) {
                downloads.put(resumableDownloads.getJSONObject(i));
            }
        } catch (Exception error) {
            Log.e(TAG, "Unable to read resumable downloads", error);
        }
        return downloads.toString();
    }

    private String downloadStatusLabel(int status) {
        switch (status) {
            case DownloadManager.STATUS_PENDING:
                return "queued";
            case DownloadManager.STATUS_RUNNING:
                return "downloading";
            case DownloadManager.STATUS_PAUSED:
                return "paused";
            case DownloadManager.STATUS_SUCCESSFUL:
                return "completed";
            case DownloadManager.STATUS_FAILED:
                return "failed";
            default:
                return "queued";
        }
    }

    @JavascriptInterface
    public void startDownload(String payloadJson) {
        try {
            JSONObject payload = new JSONObject(payloadJson);
            String type = payload.optString("streamType", "MP4").toUpperCase();
            if (!"MP4".equals(type)) {
                showToast("Choose an MP4 stream for offline download");
                return;
            }

            MoviefoxDownloadService.enqueue(context, payload);
            notifyDownloadStatusUpdate();
        } catch (Exception error) {
            Log.e(TAG, "Unable to start download", error);
            showToast("Unable to start download: " + error.getMessage());
        }
    }

    @JavascriptInterface
    public void playDownloadedVideo(String downloadId) {
        try {
            Uri localUri;
            if (downloadId.startsWith("mfx-")) {
                localUri = MoviefoxDownloadService.getDownloadedUri(context, downloadId);
            } else {
                long id = Long.parseLong(downloadId);
                localUri = downloadManager.getUriForDownloadedFile(id);
            }
            if (localUri == null) {
                showToast("This download is not ready to play");
                return;
            }

            JSONObject stream = new JSONObject();
            stream.put("url", localUri.toString());
            stream.put("type", "MP4");
            JSONArray streams = new JSONArray().put(stream);
            JSONObject payload = new JSONObject();
            payload.put("streams", streams);
            payload.put("selectedStreamIndex", 0);
            Intent intent = new Intent(context, PlayerActivity.class);
            intent.putExtra(PlayerActivity.EXTRA_PAYLOAD_JSON, payload.toString());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception error) {
            Log.e(TAG, "Unable to open downloaded video", error);
            showToast("Unable to play this download");
        }
    }

    @JavascriptInterface
    public void pauseDownload(String downloadId) {
        try {
            if (!downloadId.startsWith("mfx-")) {
                showToast("This existing download cannot be paused");
                return;
            }
            MoviefoxDownloadService.pause(context, downloadId);
            notifyDownloadStatusUpdate();
        } catch (Exception error) {
            Log.e(TAG, "Unable to pause download", error);
            showToast("Unable to pause download");
        }
    }

    @JavascriptInterface
    public void resumeDownload(String downloadId) {
        try {
            if (!downloadId.startsWith("mfx-")) {
                showToast("This existing download cannot be resumed");
                return;
            }
            MoviefoxDownloadService.resume(context, downloadId);
            notifyDownloadStatusUpdate();
        } catch (Exception error) {
            Log.e(TAG, "Unable to resume download", error);
            showToast("Unable to resume download");
        }
    }

    @JavascriptInterface
    public void cancelDownload(String downloadId) {
        try {
            if (downloadId.startsWith("mfx-")) {
                MoviefoxDownloadService.cancel(context, downloadId);
            } else {
                long id = Long.parseLong(downloadId);
                downloadManager.remove(id);
                downloadPreferences.edit().remove(downloadId).apply();
            }
            notifyDownloadStatusUpdate();
        } catch (Exception error) {
            Log.e(TAG, "Unable to cancel download", error);
            showToast("Unable to remove download");
        }
    }

    private void notifyDownloadStatusUpdate() {
        String downloadsJson = getDownloadsJson();
        String script =
            "window.DekhoAppNative && window.DekhoAppNative.onDownloadStatusUpdate(" +
            JSONObject.quote(downloadsJson) + ");";
        mainHandler.post(() -> evaluateJs(script));
    }

    @JavascriptInterface
    public void openDownloadsActivity() {
        evaluateJs("window.DekhoApp && window.DekhoApp.navigate('downloads')");
    }

    @JavascriptInterface
    public void navigateToHome() {
        evaluateJs("window.DekhoApp && window.DekhoApp.navigate('home')");
    }

    @JavascriptInterface
    public void navigateToMe() {
        evaluateJs("window.DekhoApp && window.DekhoApp.navigate('me')");
    }

    @JavascriptInterface
    public void openExploreFilters() {
        evaluateJs("window.DekhoApp && window.DekhoApp.openFilterView()");
    }

    @JavascriptInterface
    public void showToast(String message) {
        mainHandler.post(() ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        );
    }

    @JavascriptInterface
    public void shareContent(String title, String text, String url) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, title);
        intent.putExtra(Intent.EXTRA_TEXT, text + "\n" + url);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(Intent.createChooser(intent, "Share"));
    }

    @JavascriptInterface
    public void startVoiceSearch() {
        mainHandler.post(() -> {
            MainActivity activity = activityRef.get();
            if (activity != null && !activity.isFinishing()) {
                activity.startVoiceSearch();
            } else {
                showToast("Voice search is unavailable");
            }
        });
    }

    @JavascriptInterface
    public void requestNotificationPermission() {
        mainHandler.post(() -> {
            MainActivity activity = activityRef.get();
            if (activity != null && !activity.isFinishing()) {
                activity.requestNotificationPermission();
            }
        });
    }

    void onVoiceSearchResult(String query) {
        String script =
            "window.DekhoAppNative && window.DekhoAppNative.onVoiceSearchResult(" +
            JSONObject.quote(query) + ");";
        mainHandler.post(() -> evaluateJs(script));
    }

    private void evaluateJs(String script) {
        WebView webView = webViewRef.get();
        if (webView != null) {
            webView.evaluateJavascript(script, null);
        }
    }
}
