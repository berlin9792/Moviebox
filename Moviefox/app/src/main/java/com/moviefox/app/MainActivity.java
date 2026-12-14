package com.moviefox.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.media3.common.util.UnstableApi;
import androidx.webkit.WebViewAssetLoader;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@UnstableApi
public final class MainActivity extends Activity {
    private static final int REQUEST_VOICE_SEARCH = 4319;
    static final String START_URL =
        "https://appassets.androidplatform.net/assets/movieweb/index.html?app=android";
    static final String USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; K) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 MoviefoxAndroid/1.0";

    private WebView webView;
    private MoviefoxBridge bridge;
    private final OkHttpClient apiClient = new OkHttpClient();
    private WebViewAssetLoader assetLoader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.web_view);
        assetLoader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        configureWebView();
        applySystemBarInsets();

        bridge = new MoviefoxBridge(this, webView);
        webView.addJavascriptInterface(bridge, MoviefoxBridge.BRIDGE_NAME);
        bridge.attachWebView(webView);
        webView.loadUrl(START_URL);
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setUserAgentString(USER_AGENT);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(
                WebView view,
                android.webkit.WebResourceRequest request
            ) {
                Uri uri = request.getUrl();
                android.webkit.WebResourceResponse assetResponse =
                    assetLoader.shouldInterceptRequest(uri);
                if (assetResponse != null) {
                    return assetResponse;
                }
                if (
                    "appassets.androidplatform.net".equals(uri.getHost()) &&
                    uri.getPath() != null &&
                    uri.getPath().startsWith("/api/") &&
                    "GET".equalsIgnoreCase(request.getMethod())
                ) {
                    return proxyApiResource(uri);
                }
                return null;
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                android.webkit.WebResourceRequest request
            ) {
                Uri uri = request.getUrl();
                if ("appassets.androidplatform.net".equals(uri.getHost())) {
                    return false;
                }
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                try {
                    startActivity(intent);
                } catch (RuntimeException error) {
                    Toast.makeText(MainActivity.this, "Unable to open link", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public void onReceivedError(
                WebView view,
                android.webkit.WebResourceRequest request,
                android.webkit.WebResourceError error
            ) {
                if (request.isForMainFrame()) {
                    Toast.makeText(
                        MainActivity.this,
                        R.string.web_load_error,
                        Toast.LENGTH_LONG
                    ).show();
                }
            }
        });
    }

    private void applySystemBarInsets() {
        View content = findViewById(android.R.id.content);
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            int leftInset;
            int topInset;
            int rightInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets safeInsets = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                );
                leftInset = safeInsets.left;
                topInset = safeInsets.top;
                rightInset = safeInsets.right;
                bottomInset = safeInsets.bottom;
            } else {
                leftInset = insets.getSystemWindowInsetLeft();
                topInset = insets.getSystemWindowInsetTop();
                rightInset = insets.getSystemWindowInsetRight();
                bottomInset = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(leftInset, topInset, rightInset, bottomInset);
            return insets;
        });
        content.requestApplyInsets();
    }

    void startVoiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Search for a movie or series");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        try {
            startActivityForResult(intent, REQUEST_VOICE_SEARCH);
        } catch (android.content.ActivityNotFoundException error) {
            Toast.makeText(this, R.string.voice_search_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_VOICE_SEARCH || resultCode != RESULT_OK || data == null) {
            return;
        }
        ArrayList<String> results =
            data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results != null && !results.isEmpty() && bridge != null) {
            bridge.onVoiceSearchResult(results.get(0));
        }
    }

    private android.webkit.WebResourceResponse proxyApiResource(Uri uri) {
        String pathAndQuery = uri.getEncodedPath();
        if (uri.getEncodedQuery() != null) {
            pathAndQuery += "?" + uri.getEncodedQuery();
        }

        Request request = new Request.Builder()
            .url(MoviefoxBridge.API_ORIGIN + pathAndQuery)
            .header("Accept", "*/*")
            .header("User-Agent", USER_AGENT)
            .build();

        try (Response response = apiClient.newCall(request).execute()) {
            byte[] body = response.body() == null
                ? new byte[0]
                : response.body().bytes();
            String contentType = response.header("Content-Type", "application/octet-stream");
            String mimeType = contentType.split(";", 2)[0].trim();
            String encoding = contentType.contains("charset=")
                ? contentType.substring(contentType.indexOf("charset=") + 8).trim()
                : null;
            Map<String, String> headers = new HashMap<>();
            headers.put("Cache-Control", response.header("Cache-Control", "no-store"));
            headers.put("Access-Control-Allow-Origin", "*");
            return new android.webkit.WebResourceResponse(
                mimeType,
                encoding,
                response.code(),
                response.message().isEmpty() ? "OK" : response.message(),
                headers,
                new ByteArrayInputStream(body)
            );
        } catch (IOException error) {
            runOnUiThread(() ->
                Toast.makeText(this, R.string.api_load_error, Toast.LENGTH_SHORT).show()
            );
            return new android.webkit.WebResourceResponse(
                "application/json",
                "UTF-8",
                502,
                "Bad Gateway",
                new HashMap<>(),
                new ByteArrayInputStream(
                    "{\"error\":\"API request failed\"}".getBytes(StandardCharsets.UTF_8)
                )
            );
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (bridge != null) {
            bridge.detach();
        }
        if (webView != null) {
            webView.removeJavascriptInterface(MoviefoxBridge.BRIDGE_NAME);
            webView.loadUrl("about:blank");
            webView.clearHistory();
            webView.destroy();
        }
        super.onDestroy();
    }
}
