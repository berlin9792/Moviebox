package com.moviefox.app;

import android.animation.ObjectAnimator;
import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import android.view.LayoutInflater;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.util.UnstableApi;
import androidx.webkit.WebViewAssetLoader;

import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.remoteconfig.ConfigUpdate;
import com.google.firebase.remoteconfig.ConfigUpdateListener;
import com.google.firebase.remoteconfig.ConfigUpdateListenerRegistration;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import okhttp3.Cache;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@UnstableApi
public final class MainActivity extends Activity {
    private static final int REQUEST_VOICE_SEARCH = 4319;
    private static final int REQUEST_POST_NOTIFICATIONS = 4320;
    private static final long STARTUP_TIMEOUT_MS = 15000L;
    private static final long STARTUP_FADE_DURATION_MS = 180L;
    private static final String TAG = "MoviefoxFirebase";
    static final String START_URL =
        "https://appassets.androidplatform.net/assets/movieweb/index.html?app=android";
    static final String USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; K) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 MoviefoxAndroid/1.0";

    private WebView webView;
    private MoviefoxBridge bridge;
    private OkHttpClient apiClient;
    private WebViewAssetLoader assetLoader;
    private FirebaseRemoteConfig remoteConfig;
    private ConfigUpdateListenerRegistration remoteConfigListener;
    private FrameLayout startupOverlay;
    private ObjectAnimator startupOrbitAnimator;
    private Runnable dismissStartupRunnable;
    private ProgressBar startupProgress;
    private TextView startupStatus;
    private boolean webPageReady;
    private boolean startupContentReady;
    private boolean startupDismissAnimating;
    private boolean remoteConfigReady;
    private boolean updateDialogShown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        apiClient = new OkHttpClient.Builder()
            .cache(new Cache(new File(getCacheDir(), "moviefox-posters"), 32L * 1024 * 1024))
            .addNetworkInterceptor(chain -> {
                Response response = chain.proceed(chain.request());
                String path = chain.request().url().encodedPath();
                String contentType = response.header("Content-Type", "");
                if (
                    response.isSuccessful() &&
                    "/api/img".equals(path) &&
                    contentType.startsWith("image/")
                ) {
                    return response.newBuilder()
                        .header("Cache-Control", "public, max-age=604800")
                        .build();
                }
                return response;
            })
            .build();
        startupOverlay = findViewById(R.id.startup_overlay);
        startupProgress = findViewById(R.id.startup_progress);
        startupStatus = findViewById(R.id.startup_status);
        startupProgress.setIndeterminate(true);
        updateStartupProgress(0, getString(R.string.startup_starting));
        startStartupAnimation();
        dismissStartupRunnable = this::hideStartupOverlay;
        startupOverlay.postDelayed(dismissStartupRunnable, STARTUP_TIMEOUT_MS);

        webView = findViewById(R.id.web_view);
        assetLoader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        configureWebView();
        applySystemBarInsets();

        bridge = new MoviefoxBridge(this, webView);
        webView.addJavascriptInterface(bridge, MoviefoxBridge.BRIDGE_NAME);
        bridge.attachWebView(webView);
        initializeFirebase();
        startEmbeddedApi();
    }

    private void startEmbeddedApi() {
        new Thread(() -> {
            try {
                EmbeddedApiServer.start(this);
                runOnUiThread(() -> {
                    if (webView != null) {
                        updateStartupProgress(12, getString(R.string.startup_loading_app));
                        webView.loadUrl(START_URL);
                    }
                });
            } catch (Exception error) {
                Log.e(TAG, "Unable to start embedded MovieBox API", error);
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.api_load_error, Toast.LENGTH_LONG).show();
                    updateStartupProgress(100, getString(R.string.startup_load_error));
                    hideStartupOverlay();
                });
            }
        }, "moviefox-local-api").start();
    }

    private void startStartupAnimation() {
        ImageView logo = findViewById(R.id.startup_logo);
        View orbit = findViewById(R.id.startup_orbit);
        TextView tagline = findViewById(R.id.startup_tagline);
        logo.setAlpha(0f);
        logo.setScaleX(0.72f);
        logo.setScaleY(0.72f);
        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(760)
            .setInterpolator(new OvershootInterpolator(1.15f))
            .start();

        startupOrbitAnimator = ObjectAnimator.ofFloat(orbit, View.ROTATION, 0f, 360f);
        startupOrbitAnimator.setDuration(2400);
        startupOrbitAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        startupOrbitAnimator.setInterpolator(new LinearInterpolator());
        startupOrbitAnimator.start();

        tagline.setAlpha(0f);
        tagline.setTranslationY(12f);
        tagline.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(320)
            .setDuration(650)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private void updateStartupProgress(int progress, String status) {
        if (startupProgress == null || startupDismissAnimating) return;
        if (progress > 0) startupProgress.setIndeterminate(false);
        startupProgress.setProgress(Math.max(startupProgress.getProgress(), progress));
        startupStatus.setText(status);
    }

    void onStartupContentReady() {
        startupContentReady = true;
        updateStartupProgress(92, getString(R.string.startup_ready));
        maybeFinishStartup();
    }

    private void maybeFinishStartup() {
        if (!webPageReady || !startupContentReady || startupOverlay == null) return;
        if (dismissStartupRunnable != null) {
            startupOverlay.removeCallbacks(dismissStartupRunnable);
        }
        updateStartupProgress(100, getString(R.string.startup_ready));
        hideStartupOverlay();
    }

    private void hideStartupOverlay() {
        if (startupDismissAnimating || startupOverlay == null) return;
        startupDismissAnimating = true;
        if (startupOrbitAnimator != null) startupOrbitAnimator.cancel();
        startupOverlay.animate()
            .alpha(0f)
            .setDuration(STARTUP_FADE_DURATION_MS)
            .withEndAction(() -> startupOverlay.setVisibility(View.GONE))
            .start();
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

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                super.onProgressChanged(view, progress);
                if (webPageReady || startupContentReady) return;
                int startupValue = 12 + (progress * 68 / 100);
                updateStartupProgress(
                    startupValue,
                    getString(R.string.startup_loading_app_progress, progress)
                );
            }
        });
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url.startsWith(START_URL.substring(0, START_URL.indexOf('?')))) {
                    webPageReady = true;
                    if (!startupContentReady) {
                        updateStartupProgress(80, getString(R.string.startup_loading_catalog));
                    }
                    maybeFinishStartup();
                    applyMaintenanceState();
                    applyUpdateState();
                }
            }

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
                    updateStartupProgress(100, getString(R.string.startup_load_error));
                    hideStartupOverlay();
                }
            }
        });
    }

    private void initializeFirebase() {
        FirebaseApp firebaseApp = FirebaseApp.initializeApp(this);
        if (firebaseApp == null) {
            Log.e(TAG, "Firebase configuration is missing; cloud app services are disabled");
            return;
        }

        FirebaseAnalytics.getInstance(this).logEvent("moviefox_app_open", null);
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true);
        FirebaseMessaging.getInstance()
            .subscribeToTopic(MoviefoxMessagingService.MAINTENANCE_TOPIC)
            .addOnFailureListener(error ->
                Log.w(TAG, "Unable to subscribe to maintenance notifications", error)
            );

        remoteConfig = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings settings =
            new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(60)
                .build();
        remoteConfig.setConfigSettingsAsync(settings)
            .addOnCompleteListener(this, settingsTask -> {
                if (!settingsTask.isSuccessful()) {
                    Log.w(TAG, "Unable to apply Remote Config settings", settingsTask.getException());
                }
                remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
                    .addOnCompleteListener(this, defaultsTask -> {
                        if (!defaultsTask.isSuccessful()) {
                            Log.w(TAG, "Unable to load Remote Config defaults", defaultsTask.getException());
                        }
                        remoteConfigReady = true;
                        fetchRemoteConfig();
                    });
            });

        remoteConfigListener = remoteConfig.addOnConfigUpdateListener(
            new ConfigUpdateListener() {
                @Override
                public void onUpdate(ConfigUpdate update) {
                    remoteConfig.activate().addOnCompleteListener(task -> {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "Unable to activate updated Remote Config", task.getException());
                        }
                        applyMaintenanceState();
                        applyUpdateState();
                    });
                }

                @Override
                public void onError(FirebaseRemoteConfigException error) {
                    Log.w(TAG, "Remote Config live updates failed", error);
                }
            }
        );
    }

    private void fetchRemoteConfig() {
        if (remoteConfig == null || !remoteConfigReady) return;
        remoteConfig.fetchAndActivate().addOnCompleteListener(this, task -> {
            if (!task.isSuccessful()) {
                Log.w(TAG, "Unable to refresh Remote Config", task.getException());
            }
            applyMaintenanceState();
            applyUpdateState();
        });
    }

    private void applyUpdateState() {
        if (!webPageReady || remoteConfig == null || updateDialogShown) return;

        String latestVersion = remoteConfig
            .getString("latest_version")
            .trim();
        String updateUrl = remoteConfig
            .getString("update_url")
            .trim();
        String updateMessage = remoteConfig
            .getString("update_message")
            .trim();
        boolean forceUpdate = remoteConfig.getBoolean("force_update");

        if (
            latestVersion.isEmpty() ||
            updateUrl.isEmpty() ||
            !isNewerVersion(latestVersion, getInstalledVersion())
        ) {
            return;
        }

        updateDialogShown = true;
        if (updateMessage.isEmpty()) {
            updateMessage = "A new MovieFox update is available.";
        }

        View dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_moviefox_update, null);
        TextView titleView = dialogView.findViewById(R.id.update_dialog_title);
        TextView messageView = dialogView.findViewById(R.id.update_dialog_message);
        TextView updateButton = dialogView.findViewById(R.id.update_dialog_action);
        TextView nextButton = dialogView.findViewById(R.id.update_dialog_next);
        titleView.setText("MovieFox Update");
        messageView.setText(updateMessage);
        nextButton.setVisibility(forceUpdate ? View.GONE : View.VISIBLE);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(!forceUpdate)
            .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.72f);
        }
        dialog.setCanceledOnTouchOutside(!forceUpdate);

        updateButton.setOnClickListener(buttonView -> {
            if (!forceUpdate) dialog.dismiss();
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                startActivity(intent);
            } catch (RuntimeException error) {
                Toast.makeText(
                    this,
                    R.string.update_link_error,
                    Toast.LENGTH_LONG
                ).show();
            }
        });
        nextButton.setOnClickListener(buttonView -> dialog.dismiss());
        dialog.show();
    }

    private String getInstalledVersion() {
        try {
            return getPackageManager()
                .getPackageInfo(getPackageName(), 0)
                .versionName;
        } catch (PackageManager.NameNotFoundException error) {
            return "0";
        }
    }

    private boolean isNewerVersion(String latest, String installed) {
        String[] latestParts = latest.split("\\.");
        String[] installedParts = installed.split("\\.");
        int count = Math.max(latestParts.length, installedParts.length);
        for (int i = 0; i < count; i++) {
            int latestPart = i < latestParts.length
                ? parseVersionPart(latestParts[i])
                : 0;
            int installedPart = i < installedParts.length
                ? parseVersionPart(installedParts[i])
                : 0;
            if (latestPart != installedPart) {
                return latestPart > installedPart;
            }
        }
        return false;
    }

    private int parseVersionPart(String part) {
        try {
            String numeric = part.replaceAll("[^0-9]", "");
            return numeric.isEmpty() ? 0 : Integer.parseInt(numeric);
        } catch (NumberFormatException error) {
            return 0;
        }
    }

    private void applyMaintenanceState() {
        if (!webPageReady || remoteConfig == null || webView == null) return;
        boolean enabled = remoteConfig.getBoolean("maintenance_mode");
        String message = remoteConfig.getString("maintenance_message");
        String script =
            "window.DekhoAppNative && window.DekhoAppNative.onMaintenanceState(" +
            enabled + "," + JSONObject.quote(message) + ");";
        webView.evaluateJavascript(script, null);
    }

    void requestNotificationPermission() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        ) {
            android.content.SharedPreferences preferences =
                getSharedPreferences("moviefox_notifications", MODE_PRIVATE);
            if (preferences.getBoolean("permission_prompted", false)) return;
            preferences.edit().putBoolean("permission_prompted", true).apply();
            requestPermissions(
                new String[] {Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_POST_NOTIFICATIONS
            );
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchRemoteConfig();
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
        if (startupOverlay != null) {
            if (dismissStartupRunnable != null) {
                startupOverlay.removeCallbacks(dismissStartupRunnable);
            }
            startupOverlay.animate().cancel();
        }
        if (startupOrbitAnimator != null) startupOrbitAnimator.cancel();
        if (remoteConfigListener != null) {
            remoteConfigListener.remove();
            remoteConfigListener = null;
        }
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
