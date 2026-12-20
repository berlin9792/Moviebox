package com.moviefox.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PictureInPictureParams;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Rational;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.okhttp.OkHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.dash.DashMediaSource;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.ui.PlayerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@UnstableApi
public final class PlayerActivity extends Activity {
    static final String EXTRA_PAYLOAD_JSON = "extra_player_payload_json";
    private static final MediaType JSON =
        MediaType.parse("application/json; charset=utf-8");
    private static final long SEEK_INCREMENT_MS = 10_000L;
    private static final int DISPLAY_FIT = 0;
    private static final int DISPLAY_FILL = 1;
    private static final int DISPLAY_ZOOM = 2;
    private static final int DISPLAY_FIXED_WIDTH = 3;
    private static final int DISPLAY_FIXED_HEIGHT = 4;
    private static final int DISPLAY_WIDE = 5;
    private static final int DISPLAY_CLASSIC = 6;
    private static final int DISPLAY_CINEMA = 7;
    private static final int DISPLAY_MODE_COUNT = 8;

    private ExoPlayer exoPlayer;
    private PlayerView playerView;
    private AspectRatioFrameLayout contentFrame;
    private JSONObject payload;
    private JSONArray streams;
    private JSONArray seasons;
    private int selectedStreamIndex;
    private int displayMode = DISPLAY_FIT;
    private int currentSeason;
    private int currentEpisode;
    private int episodeRequestId;
    private TextView titleView;
    private TextView subtitleView;
    private TextView qualityView;
    private TextView episodeView;
    private View displayView;
    private TextView rewindFeedback;
    private TextView forwardFeedback;
    private LinearLayout topBar;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final OkHttpClient httpClient = new OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build();
    private Runnable feedbackHide;
    private float displayAspectRatio;
    private int previousRequestedOrientation;
    private boolean fullscreen;
    private boolean episodeEndHandled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        previousRequestedOrientation = getRequestedOrientation();
        playerView = findViewById(R.id.player_view);
        contentFrame = playerView.findViewById(androidx.media3.ui.R.id.exo_content_frame);
        String payloadJson = getIntent().getStringExtra(EXTRA_PAYLOAD_JSON);
        if (payloadJson == null) {
            finishWithError();
            return;
        }

        try {
            payload = new JSONObject(payloadJson);
            streams = payload.optJSONArray("streams");
            seasons = payload.optJSONArray("seasons");
            currentSeason = payload.optInt("se", 0);
            currentEpisode = payload.optInt("ep", 0);
            selectedStreamIndex = payload.optInt("selectedStreamIndex", 0);
            if (streams != null && streams.length() > 0) {
                selectedStreamIndex = Math.max(
                    0,
                    Math.min(selectedStreamIndex, streams.length() - 1)
                );
            }
            JSONObject stream = selectStream(payload);
            if (stream == null) {
                finishWithError();
                return;
            }
            titleView = findViewById(R.id.player_title);
            subtitleView = findViewById(R.id.player_subtitle);
            qualityView = playerView.findViewById(R.id.player_quality);
            episodeView = playerView.findViewById(R.id.player_episode_button);
            displayView = playerView.findViewById(R.id.player_display_button);
            topBar = findViewById(R.id.player_top_bar);
            rewindFeedback = findViewById(R.id.player_rewind_feedback);
            forwardFeedback = findViewById(R.id.player_forward_feedback);
            titleView.setText(payload.optString("title", "MovieFox"));
            findViewById(R.id.player_close_button).setOnClickListener(view -> finish());
            qualityView.setOnClickListener(view -> showQualityPicker());
            episodeView.setOnClickListener(view -> showEpisodePicker());
            displayView.setOnClickListener(view -> onDisplayButtonTapped());
            displayView.setContentDescription(getString(R.string.player_display_button));
            boolean hasSeasons = seasons != null && seasons.length() > 0;
            episodeView.setVisibility(
                hasSeasons ? View.VISIBLE : View.GONE
            );
            updatePlaybackLabels(stream);

            exoPlayer = new ExoPlayer.Builder(this)
                .setSeekBackIncrementMs(SEEK_INCREMENT_MS)
                .setSeekForwardIncrementMs(SEEK_INCREMENT_MS)
                .build();
            exoPlayer.addListener(new Player.Listener() {
                @Override
                public void onPlayerError(androidx.media3.common.PlaybackException error) {
                    Toast.makeText(
                        PlayerActivity.this,
                        R.string.player_error,
                        Toast.LENGTH_LONG
                    ).show();
                }

                @Override
                public void onPlaybackStateChanged(int playbackState) {
                    if (playbackState == Player.STATE_ENDED) {
                        playNextEpisodeIfAvailable();
                    }
                }

                @Override
                public void onVideoSizeChanged(androidx.media3.common.VideoSize videoSize) {
                    if (displayAspectRatio > 0f) {
                        contentFrame.post(() -> contentFrame.setAspectRatio(displayAspectRatio));
                    }
                }
            });
            playerView.setPlayer(exoPlayer);
            applyVelvetControlStyle();
            playerView.setControllerVisibilityListener(
                (PlayerView.ControllerVisibilityListener)
                    visibility -> topBar.setVisibility(visibility)
            );
            installDoubleTapSeeking();
            exoPlayer.setMediaSource(createMediaSource(stream));
            exoPlayer.prepare();
            exoPlayer.setPlayWhenReady(true);
        } catch (Exception error) {
            android.util.Log.e("MovieFoxPlayer", "Unable to initialize playback", error);
            finishWithError();
        }
    }

    private void applyVelvetControlStyle() {
        int[] controlIds = {
            androidx.media3.ui.R.id.exo_play_pause,
            androidx.media3.ui.R.id.exo_prev,
            androidx.media3.ui.R.id.exo_next,
            androidx.media3.ui.R.id.exo_rew_with_amount,
            androidx.media3.ui.R.id.exo_ffwd_with_amount,
            androidx.media3.ui.R.id.exo_overflow_show,
            androidx.media3.ui.R.id.exo_subtitle,
            androidx.media3.ui.R.id.exo_settings,
            androidx.media3.ui.R.id.exo_fullscreen,
            androidx.media3.ui.R.id.exo_overflow_hide,
            androidx.media3.ui.R.id.exo_minimal_fullscreen,
        };
        for (int controlId : controlIds) {
            View control = playerView.findViewById(controlId);
            if (control != null) {
                control.setBackgroundResource(R.drawable.player_velvet_button);
                control.setBackgroundTintList(null);
            }
        }
    }

    private MediaSource createMediaSource(JSONObject stream) throws Exception {
        String url = getStreamUrl(stream);
        if (url == null || url.isEmpty()) {
            throw new IllegalArgumentException("Selected stream has no URL");
        }

        Map<String, String> headers = readHeaders(stream.optJSONObject("headers"));
        DataSource.Factory dataSourceFactory;
        String scheme = Uri.parse(url).getScheme();
        if ("content".equalsIgnoreCase(scheme) || "file".equalsIgnoreCase(scheme)) {
            dataSourceFactory = new DefaultDataSource.Factory(this);
        } else {
            OkHttpDataSource.Factory httpDataSourceFactory =
                new OkHttpDataSource.Factory(httpClient);
            if (!headers.isEmpty()) {
                httpDataSourceFactory.setDefaultRequestProperties(headers);
            }
            dataSourceFactory = httpDataSourceFactory;
        }

        String type = stream.optString("type", "MP4").toUpperCase();
        MediaItem.Builder itemBuilder = new MediaItem.Builder()
            .setUri(Uri.parse(url))
            .setSubtitleConfigurations(
                Arrays.asList(readSubtitles(payload.optJSONArray("subtitles")))
            );
        if ("DASH".equals(type)) {
            itemBuilder.setMimeType(MimeTypes.APPLICATION_MPD);
        } else if ("HLS".equals(type)) {
            itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8);
        }

        MediaItem mediaItem = itemBuilder.build();
        if ("DASH".equals(type)) {
            return new DashMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem);
        }
        if ("HLS".equals(type)) {
            return new HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem);
        }
        return new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem);
    }

    private void updatePlaybackLabels(JSONObject stream) {
        String type = stream.optString("type", "MP4").toUpperCase();
        String quality = stream.optString(
            "qualityLabel",
            stream.optString("label", type)
        );
        int height = stream.optInt("height", 0);
        subtitleView.setText(
            currentSeason > 0 && currentEpisode > 0
                ? "S" + currentSeason + " · E" + currentEpisode + "  •  " + quality
                : quality
        );
        qualityView.setText(height > 0 ? height + "p" : type);
        if (currentSeason > 0 && currentEpisode > 0) {
            episodeView.setText("S" + currentSeason + " E" + currentEpisode);
        } else {
            episodeView.setText(R.string.player_episodes);
        }
    }

    private void showQualityPicker() {
        if (streams == null || streams.length() < 2) {
            Toast.makeText(this, R.string.player_only_one_quality, Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[streams.length()];
        for (int i = 0; i < streams.length(); i++) {
            labels[i] = formatQuality(streams.optJSONObject(i));
        }
        new AlertDialog.Builder(this)
            .setTitle(R.string.player_quality_title)
            .setSingleChoiceItems(labels, selectedStreamIndex, (dialog, index) -> {
                dialog.dismiss();
                switchQuality(index);
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void onDisplayButtonTapped() {
        if (!fullscreen) {
            displayMode = DISPLAY_FIT;
            applyDisplayMode(displayMode);
            toggleFullscreen();
            Toast.makeText(this, R.string.player_enter_fullscreen, Toast.LENGTH_SHORT).show();
            return;
        }

        displayMode = (displayMode + 1) % DISPLAY_MODE_COUNT;
        applyDisplayMode(displayMode);
        displayView.announceForAccessibility(getDisplayModeLabel(displayMode));
        Toast.makeText(this, getDisplayModeLabel(displayMode), Toast.LENGTH_SHORT).show();
    }

    private String getDisplayModeLabel(int mode) {
        switch (mode) {
            case DISPLAY_FILL:
                return getString(R.string.player_display_fill);
            case DISPLAY_ZOOM:
                return getString(R.string.player_display_zoom);
            case DISPLAY_FIXED_WIDTH:
                return getString(R.string.player_display_fixed_width);
            case DISPLAY_FIXED_HEIGHT:
                return getString(R.string.player_display_fixed_height);
            case DISPLAY_WIDE:
                return getString(R.string.player_display_wide);
            case DISPLAY_CLASSIC:
                return getString(R.string.player_display_classic);
            case DISPLAY_CINEMA:
                return getString(R.string.player_display_cinema);
            default:
                return getString(R.string.player_display_fit);
        }
    }

    private void applyDisplayMode(int mode) {
        displayAspectRatio = 0f;
        int resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT;
        switch (mode) {
            case DISPLAY_FILL:
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL;
                break;
            case DISPLAY_ZOOM:
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM;
                break;
            case DISPLAY_FIXED_WIDTH:
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH;
                break;
            case DISPLAY_FIXED_HEIGHT:
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT;
                break;
            case DISPLAY_WIDE:
                displayAspectRatio = 16f / 9f;
                break;
            case DISPLAY_CLASSIC:
                displayAspectRatio = 4f / 3f;
                break;
            case DISPLAY_CINEMA:
                displayAspectRatio = 21f / 9f;
                break;
            default:
                break;
        }
        playerView.setResizeMode(resizeMode);
        if (displayAspectRatio > 0f) {
            contentFrame.setAspectRatio(displayAspectRatio);
        }
    }

    private void toggleFullscreen() {
        fullscreen = !fullscreen;
        setRequestedOrientation(
            fullscreen
                ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : previousRequestedOrientation
        );
        applySystemBarVisibility();
    }

    private void applySystemBarVisibility() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller == null) return;
            if (fullscreen) {
                controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
                controller.hide(WindowInsets.Type.systemBars());
            } else {
                controller.show(WindowInsets.Type.systemBars());
            }
            return;
        }

        View decorView = getWindow().getDecorView();
        if (fullscreen) {
            decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        } else {
            decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }

    private String formatQuality(JSONObject stream) {
        if (stream == null) return "Unknown";
        int height = stream.optInt("height", 0);
        String type = stream.optString("type", "MP4").toUpperCase();
        String label = stream.optString("qualityLabel", stream.optString("label", ""));
        return (height > 0 ? height + "p" : (label.isEmpty() ? type : label))
            + " · " + type;
    }

    private void switchQuality(int index) {
        if (streams == null || index < 0 || index >= streams.length()) return;
        JSONObject stream = streams.optJSONObject(index);
        if (stream == null || exoPlayer == null) return;
        long position = exoPlayer.getCurrentPosition();
        boolean wasPlaying = exoPlayer.getPlayWhenReady();
        try {
            exoPlayer.setMediaSource(createMediaSource(stream));
            exoPlayer.prepare();
            exoPlayer.seekTo(position);
            exoPlayer.setPlayWhenReady(wasPlaying);
            selectedStreamIndex = index;
            payload.put("selectedStreamIndex", index);
            payload.put("selectedStream", stream);
            updatePlaybackLabels(stream);
        } catch (Exception error) {
            android.util.Log.e("MovieFoxPlayer", "Unable to switch stream quality", error);
            Toast.makeText(this, R.string.player_error, Toast.LENGTH_LONG).show();
        }
    }

    private void showEpisodePicker() {
        if (seasons == null || seasons.length() == 0) return;
        if (seasons.length() == 1) {
            showEpisodePickerForSeason(seasons.optJSONObject(0));
            return;
        }
        String[] labels = new String[seasons.length()];
        int checkedIndex = 0;
        for (int i = 0; i < seasons.length(); i++) {
            JSONObject season = seasons.optJSONObject(i);
            int seasonNumber = season == null ? i + 1 : season.optInt("se", i + 1);
            labels[i] = "Season " + seasonNumber;
            if (seasonNumber == currentSeason) checkedIndex = i;
        }
        new AlertDialog.Builder(this)
            .setTitle(R.string.player_season_title)
            .setSingleChoiceItems(labels, checkedIndex, (dialog, index) -> {
                dialog.dismiss();
                showEpisodePickerForSeason(seasons.optJSONObject(index));
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void showEpisodePickerForSeason(JSONObject season) {
        if (season == null) return;
        int seasonNumber = season.optInt("se", 1);
        int episodeCount = Math.max(1, season.optInt("maxEp", 1));
        String[] labels = new String[episodeCount];
        for (int i = 0; i < episodeCount; i++) {
            labels[i] = "Episode " + (i + 1);
        }
        new AlertDialog.Builder(this)
            .setTitle(R.string.player_episode_title)
            .setSingleChoiceItems(
                labels,
                seasonNumber == currentSeason
                    ? Math.max(0, Math.min(currentEpisode - 1, episodeCount - 1))
                    : 0,
                (dialog, index) -> {
                    dialog.dismiss();
                    if (seasonNumber != currentSeason || index + 1 != currentEpisode) {
                        loadEpisode(seasonNumber, index + 1);
                    }
                }
            )
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void loadEpisode(int season, int episode) {
        int requestId = ++episodeRequestId;
        Toast loadingToast = Toast.makeText(
            this,
            R.string.player_episode_loading,
            Toast.LENGTH_SHORT
        );
        loadingToast.show();
        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("subjectId", payload.optString("subjectId"));
            requestBody.put("detailPath", payload.optString("detailPath"));
            requestBody.put("se", season);
            requestBody.put("ep", episode);
        } catch (JSONException error) {
            Toast.makeText(this, R.string.player_episode_load_error, Toast.LENGTH_LONG).show();
            return;
        }

        new Thread(() -> {
            try {
                Request.Builder requestBuilder = new Request.Builder()
                    .url(MoviefoxBridge.API_PLAY_URL)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .header("User-Agent", MainActivity.USER_AGENT)
                    .header("X-User-Lang", payload.optString("userLang", "en"))
                    .header("X-User-Aid", payload.optString("userAid", ""))
                    .post(RequestBody.create(requestBody.toString(), JSON));
                String token = payload.optString("userToken", "");
                if (!token.isEmpty()) requestBuilder.header("X-User-Token", token);
                JSONObject result;
                try (Response response = httpClient.newCall(requestBuilder.build()).execute()) {
                    if (!response.isSuccessful() || response.body() == null) {
                        throw new IllegalStateException("Episode API returned HTTP " + response.code());
                    }
                    result = new JSONObject(response.body().string());
                }
                JSONArray options = result.optJSONArray("options");
                if (options == null || options.length() == 0) {
                    throw new IllegalStateException("Episode has no playable streams");
                }
                JSONArray subtitles = fetchEpisodeSubtitles(season, episode);
                runOnUiThread(() -> {
                    if (requestId != episodeRequestId || isFinishing() || isDestroyed()) return;
                    int qualityIndex = findClosestQuality(options);
                    try {
                        JSONObject stream = options.getJSONObject(qualityIndex);
                        MediaSource mediaSource = createMediaSource(stream);
                        payload.put("se", season);
                        payload.put("ep", episode);
                        payload.put("streams", options);
                        payload.put("subtitles", subtitles);
                        payload.put("selectedStreamIndex", qualityIndex);
                        payload.put("selectedStream", stream);
                        streams = options;
                        currentSeason = season;
                        currentEpisode = episode;
                        selectedStreamIndex = qualityIndex;
                        episodeEndHandled = false;
                        exoPlayer.setMediaSource(mediaSource);
                        exoPlayer.prepare();
                        exoPlayer.seekTo(0);
                        exoPlayer.setPlayWhenReady(true);
                        updatePlaybackLabels(stream);
                    } catch (Exception error) {
                        android.util.Log.e("MovieFoxPlayer", "Unable to play selected episode", error);
                        Toast.makeText(
                            this,
                            R.string.player_episode_load_error,
                            Toast.LENGTH_LONG
                        ).show();
                    }
                });
            } catch (Exception error) {
                android.util.Log.e("MovieFoxPlayer", "Unable to resolve selected episode", error);
                runOnUiThread(() -> {
                    if (requestId == episodeRequestId && !isFinishing()) {
                        Toast.makeText(
                            this,
                            R.string.player_episode_load_error,
                            Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }
        }, "moviefox-episode-resolver").start();
    }

    private void playNextEpisodeIfAvailable() {
        if (episodeEndHandled || seasons == null || seasons.length() == 0) return;
        int currentSeasonIndex = -1;
        JSONObject activeSeason = null;
        for (int i = 0; i < seasons.length(); i++) {
            JSONObject season = seasons.optJSONObject(i);
            if (season != null && season.optInt("se", i + 1) == currentSeason) {
                currentSeasonIndex = i;
                activeSeason = season;
                break;
            }
        }
        if (activeSeason == null) return;

        int maxEpisode = Math.max(1, activeSeason.optInt("maxEp", 1));
        episodeEndHandled = true;
        if (currentEpisode < maxEpisode) {
            loadEpisode(currentSeason, currentEpisode + 1);
            return;
        }
        if (currentSeasonIndex + 1 < seasons.length()) {
            JSONObject nextSeason = seasons.optJSONObject(currentSeasonIndex + 1);
            if (nextSeason != null) {
                loadEpisode(nextSeason.optInt("se", currentSeasonIndex + 2), 1);
            }
        }
    }

    private JSONArray fetchEpisodeSubtitles(int season, int episode) {
        Uri subtitlesUri = Uri.parse(MoviefoxBridge.API_ORIGIN + "/api/subtitles")
            .buildUpon()
            .appendQueryParameter("subjectId", payload.optString("subjectId"))
            .appendQueryParameter("detailPath", payload.optString("detailPath"))
            .appendQueryParameter("se", Integer.toString(season))
            .appendQueryParameter("ep", Integer.toString(episode))
            .build();
        Request.Builder requestBuilder = new Request.Builder()
            .url(subtitlesUri.toString())
            .header("Accept", "application/json")
            .header("User-Agent", MainActivity.USER_AGENT)
            .header("X-User-Lang", payload.optString("userLang", "en"))
            .header("X-User-Aid", payload.optString("userAid", ""));
        String token = payload.optString("userToken", "");
        if (!token.isEmpty()) requestBuilder.header("X-User-Token", token);
        try (Response response = httpClient.newCall(requestBuilder.build()).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IllegalStateException(
                    "Subtitle API returned HTTP " + response.code()
                );
            }
            return new JSONObject(response.body().string()).optJSONArray("subtitles");
        } catch (Exception error) {
            android.util.Log.w("MovieFoxPlayer", "Unable to refresh episode subtitles", error);
            return new JSONArray();
        }
    }

    private int findClosestQuality(JSONArray options) {
        JSONObject current = streams == null ? null : streams.optJSONObject(selectedStreamIndex);
        if (current == null) return 0;
        int height = current.optInt("height", 0);
        String type = current.optString("type", "");
        for (int i = 0; i < options.length(); i++) {
            JSONObject candidate = options.optJSONObject(i);
            if (
                candidate != null &&
                candidate.optInt("height", 0) == height &&
                candidate.optString("type", "").equalsIgnoreCase(type)
            ) {
                return i;
            }
        }
        return 0;
    }

    private void installDoubleTapSeeking() {
        GestureDetector detector = new GestureDetector(
            this,
            new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent event) {
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent event) {
                    float x = event.getX();
                    float width = playerView.getWidth();
                    if (x < width / 3f) {
                        seekBy(-SEEK_INCREMENT_MS);
                        showSeekFeedback(rewindFeedback);
                    } else if (x > width * 2f / 3f) {
                        seekBy(SEEK_INCREMENT_MS);
                        showSeekFeedback(forwardFeedback);
                    } else {
                        playerView.showController();
                    }
                    return true;
                }
            }
        );
        playerView.setOnTouchListener((view, event) -> {
            detector.onTouchEvent(event);
            return false;
        });
    }

    private void seekBy(long offsetMs) {
        if (exoPlayer == null) return;
        long target = Math.max(0L, exoPlayer.getCurrentPosition() + offsetMs);
        if (exoPlayer.getDuration() != C.TIME_UNSET) {
            target = Math.min(target, exoPlayer.getDuration());
        }
        exoPlayer.seekTo(target);
    }

    private void showSeekFeedback(TextView feedback) {
        if (feedbackHide != null) mainHandler.removeCallbacks(feedbackHide);
        rewindFeedback.setVisibility(android.view.View.GONE);
        forwardFeedback.setVisibility(android.view.View.GONE);
        feedback.setVisibility(android.view.View.VISIBLE);
        feedbackHide = () -> feedback.setVisibility(android.view.View.GONE);
        mainHandler.postDelayed(feedbackHide, 900);
    }

    private JSONObject selectStream(JSONObject payload) throws Exception {
        JSONArray streams = payload.optJSONArray("streams");
        int selectedIndex = payload.optInt("selectedStreamIndex", 0);
        if (streams != null && streams.length() > 0) {
            int safeIndex = Math.max(0, Math.min(selectedIndex, streams.length() - 1));
            return streams.getJSONObject(safeIndex);
        }
        return payload.optJSONObject("selectedStream");
    }

    private String getStreamUrl(JSONObject stream) {
        String[] keys = {"directUrl", "direct_url", "webUrl", "web_url", "url"};
        for (String key : keys) {
            String value = stream.optString(key, "");
            if (!value.isEmpty()) {
                return value;
            }
        }
        return null;
    }

    private Map<String, String> readHeaders(JSONObject headersJson) {
        Map<String, String> headers = new HashMap<>();
        if (headersJson == null) {
            return headers;
        }
        JSONArray names = headersJson.names();
        if (names == null) {
            return headers;
        }
        for (int i = 0; i < names.length(); i++) {
            String name = names.optString(i);
            headers.put(name, headersJson.optString(name));
        }
        return headers;
    }

    private MediaItem.SubtitleConfiguration[] readSubtitles(JSONArray subtitlesJson) {
        if (subtitlesJson == null || subtitlesJson.length() == 0) {
            return new MediaItem.SubtitleConfiguration[0];
        }
        MediaItem.SubtitleConfiguration[] configurations =
            new MediaItem.SubtitleConfiguration[subtitlesJson.length()];
        int count = 0;
        for (int i = 0; i < subtitlesJson.length(); i++) {
            JSONObject subtitle = subtitlesJson.optJSONObject(i);
            if (subtitle == null) {
                continue;
            }
            String url = subtitle.optString("url", "");
            if (url.isEmpty()) {
                continue;
            }
            String format = subtitle.optString("format", "vtt").toLowerCase();
            String mimeType = "srt".equals(format)
                ? MimeTypes.APPLICATION_SUBRIP
                : MimeTypes.TEXT_VTT;
            configurations[count++] =
                new MediaItem.SubtitleConfiguration.Builder(Uri.parse(url))
                    .setMimeType(mimeType)
                    .setLanguage(subtitle.optString("lan", ""))
                    .setLabel(subtitle.optString("lanName", ""))
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build();
        }
        MediaItem.SubtitleConfiguration[] result =
            new MediaItem.SubtitleConfiguration[count];
        System.arraycopy(configurations, 0, result, 0, count);
        return result;
    }

    private void finishWithError() {
        Toast.makeText(this, R.string.player_error, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onStop() {
        if (exoPlayer != null && !isInPictureInPictureMode()) {
            exoPlayer.pause();
        }
        super.onStop();
    }

    @Override
    public void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            exoPlayer != null &&
            exoPlayer.isPlaying()
        ) {
            PictureInPictureParams params = new PictureInPictureParams.Builder()
                .setAspectRatio(new Rational(16, 9))
                .build();
            enterPictureInPictureMode(params);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && fullscreen) {
            applySystemBarVisibility();
        }
    }

    @Override
    protected void onDestroy() {
        if (playerView != null) {
            playerView.setPlayer(null);
        }
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
        super.onDestroy();
    }
}
