package com.moviefox.app;

import android.content.Context;

import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

final class EmbeddedApiServer {
    private static final int PORT = 8765;
    private static final String HEALTH_URL = "http://127.0.0.1:" + PORT + "/api/health";

    private EmbeddedApiServer() {}

    static void start(Context context) throws IOException, InterruptedException {
        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(context.getApplicationContext()));
        }
        Python.getInstance()
            .getModule("moviebox")
            .callAttr("start_embedded_server", PORT);

        OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(1, TimeUnit.SECONDS)
            .readTimeout(1, TimeUnit.SECONDS)
            .build();
        Request request = new Request.Builder().url(HEALTH_URL).build();
        IOException lastError = null;
        for (int attempt = 0; attempt < 20; attempt++) {
            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) return;
                lastError = new IOException("Local API health check returned HTTP " + response.code());
            } catch (IOException error) {
                lastError = error;
            }
            Thread.sleep(250);
        }
        throw new IOException("Embedded API server did not become ready", lastError);
    }
}
