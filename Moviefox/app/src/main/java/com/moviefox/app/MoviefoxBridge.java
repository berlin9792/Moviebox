package com.moviefox.app;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.media3.common.util.UnstableApi;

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
    static final String API_PLAY_URL =
        "https://dekhodev.dekhohatke.store/api/play";
    static final String USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; K) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 MoviefoxAndroid/1.0";

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final String TAG = "MoviefoxBridge";

    private final Context context;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final OkHttpClient httpClient = new OkHttpClient.Builder().build();
    private WeakReference<WebView> webViewRef;

    MoviefoxBridge(Context context, WebView webView) {
        this.context = context.getApplicationContext();
        webViewRef = new WeakReference<>(webView);
    }

    void attachWebView(WebView webView) {
        webViewRef = new WeakReference<>(webView);
    }

    void detach() {
        webViewRef.clear();
        executor.shutdownNow();
    }

    @JavascriptInterface
    public void onPageStateChanged(String stateJson) {
        Log.d(TAG, "Page state: " + stateJson);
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

    @JavascriptInterface
    public String getDownloadsJson() {
        return "[]";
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
        showToast("Voice search is not configured in this build");
    }

    private void evaluateJs(String script) {
        WebView webView = webViewRef.get();
        if (webView != null) {
            webView.evaluateJavascript(script, null);
        }
    }
}
