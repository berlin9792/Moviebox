package com.moviefox.app;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Rational;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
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
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

@UnstableApi
public final class PlayerActivity extends Activity {
    static final String EXTRA_PAYLOAD_JSON = "extra_player_payload_json";

    private ExoPlayer exoPlayer;
    private PlayerView playerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        playerView = findViewById(R.id.player_view);
        String payloadJson = getIntent().getStringExtra(EXTRA_PAYLOAD_JSON);
        if (payloadJson == null) {
            finishWithError();
            return;
        }

        try {
            JSONObject payload = new JSONObject(payloadJson);
            JSONObject stream = selectStream(payload);
            if (stream == null) {
                finishWithError();
                return;
            }
            TextView titleView = findViewById(R.id.player_title);
            TextView subtitleView = findViewById(R.id.player_subtitle);
            TextView qualityView = findViewById(R.id.player_quality);
            titleView.setText(payload.optString("title", "MovieFox"));
            String type = stream.optString("type", "MP4").toUpperCase();
            String quality = stream.optString(
                "qualityLabel",
                stream.optString("label", type)
            );
            subtitleView.setText(quality);
            int height = stream.optInt("height", 0);
            qualityView.setText(height > 0 ? height + "p" : type);
            findViewById(R.id.player_close_button).setOnClickListener(view -> finish());

            String url = getStreamUrl(stream);
            if (url == null || url.isEmpty()) {
                finishWithError();
                return;
            }

            Map<String, String> headers = readHeaders(stream.optJSONObject("headers"));
            DataSource.Factory dataSourceFactory;
            String scheme = Uri.parse(url).getScheme();
            if ("content".equalsIgnoreCase(scheme) || "file".equalsIgnoreCase(scheme)) {
                dataSourceFactory = new DefaultDataSource.Factory(this);
            } else {
                OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(8, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .build();
                OkHttpDataSource.Factory httpDataSourceFactory =
                    new OkHttpDataSource.Factory(okHttpClient);
                if (!headers.isEmpty()) {
                    httpDataSourceFactory.setDefaultRequestProperties(headers);
                }
                dataSourceFactory = httpDataSourceFactory;
            }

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
            MediaSource mediaSource;
            if ("DASH".equals(type)) {
                mediaSource = new DashMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(mediaItem);
            } else if ("HLS".equals(type)) {
                mediaSource = new HlsMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(mediaItem);
            } else {
                mediaSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(mediaItem);
            }

            exoPlayer = new ExoPlayer.Builder(this).build();
            exoPlayer.addListener(new Player.Listener() {
                @Override
                public void onPlayerError(androidx.media3.common.PlaybackException error) {
                    Toast.makeText(
                        PlayerActivity.this,
                        R.string.player_error,
                        Toast.LENGTH_LONG
                    ).show();
                }
            });
            playerView.setPlayer(exoPlayer);
            exoPlayer.setMediaSource(mediaSource);
            exoPlayer.prepare();
            exoPlayer.setPlayWhenReady(true);
        } catch (Exception error) {
            finishWithError();
        }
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
