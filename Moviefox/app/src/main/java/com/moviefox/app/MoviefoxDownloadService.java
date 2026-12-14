package com.moviefox.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class MoviefoxDownloadService extends Service {
    private static final String TAG = "MoviefoxDownloads";
    private static final String PREFS_NAME = "moviefox_resumable_downloads";
    private static final String CHANNEL_ID = "moviefox_downloads";
    private static final int NOTIFICATION_ID = 4701;
    private static final String ID_PREFIX = "mfx-";

    private static final Object STATE_LOCK = new Object();
    private static final ConcurrentHashMap<String, Call> ACTIVE_CALLS =
        new ConcurrentHashMap<>();

    private final AtomicBoolean processing = new AtomicBoolean(false);
    private final OkHttpClient httpClient = new OkHttpClient.Builder().build();
    private ExecutorService executor;

    static String enqueue(Context context, JSONObject payload) throws Exception {
        String url = payload.optString("directUrl",
            payload.optString("direct_url", payload.optString("url", ""))).trim();
        Uri uri = Uri.parse(url);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            throw new IllegalArgumentException("Invalid download URL");
        }

        String streamType = payload.optString("streamType", "MP4").toUpperCase();
        if (!"MP4".equals(streamType)) {
            throw new IllegalArgumentException("Only MP4 downloads are supported");
        }

        String id = ID_PREFIX + UUID.randomUUID();
        String requestedName = payload.optString("fileName", "Moviefox_video.mp4")
            .replaceAll("[^A-Za-z0-9._ -]", "_")
            .trim();
        if (requestedName.isEmpty()) requestedName = "Moviefox_video.mp4";
        if (!requestedName.toLowerCase().endsWith(".mp4")) requestedName += ".mp4";

        JSONObject record = new JSONObject();
        record.put("downloadId", id);
        record.put("managedBy", "moviefox");
        record.put("url", url);
        record.put("headers", payload.optJSONObject("headers") == null
            ? new JSONObject()
            : payload.optJSONObject("headers"));
        record.put("fileName", id.substring(ID_PREFIX.length()) + "_" + requestedName);
        record.put("title", payload.optString("title", "Video"));
        record.put("posterUrl", payload.optString("posterUrl", ""));
        record.put("qualityLabel", payload.optString("qualityLabel", "MP4"));
        record.put("status", "queued");
        record.put("downloadedBytes", 0);
        record.put("totalBytes", -1);
        record.put("createdAt", System.currentTimeMillis());
        record.put("etag", "");
        record.put("error", "");
        saveRecord(context, id, record);
        startService(context);
        return id;
    }

    static void pause(Context context, String id) {
        Call call;
        synchronized (STATE_LOCK) {
            JSONObject record = getRecord(context, id);
            if (record == null) throw new IllegalArgumentException("Download not found");
            String status = record.optString("status", "");
            if (!"downloading".equals(status) && !"queued".equals(status)) return;
            setStatus(context, id, record, "paused", "");
            call = ACTIVE_CALLS.get(id);
        }
        if (call != null) call.cancel();
    }

    static void resume(Context context, String id) {
        Call call;
        synchronized (STATE_LOCK) {
            JSONObject record = getRecord(context, id);
            if (record == null) throw new IllegalArgumentException("Download not found");
            String status = record.optString("status", "");
            if (!"paused".equals(status) && !"failed".equals(status)) return;
            call = ACTIVE_CALLS.get(id);
            setStatus(context, id, record, call == null ? "queued" : "resume_requested", "");
        }
        if (call != null) {
            call.cancel();
        } else {
            startService(context);
        }
    }

    static void cancel(Context context, String id) {
        JSONObject record;
        Call call;
        synchronized (STATE_LOCK) {
            record = getRecord(context, id);
            if (record == null) throw new IllegalArgumentException("Download not found");
            call = ACTIVE_CALLS.get(id);
            if (call != null) setStatus(context, id, record, "cancelling", "");
        }
        if (call != null) {
            call.cancel();
            return;
        }
        deleteFiles(context, id, record);
        removeRecord(context, id);
    }

    static Uri getDownloadedUri(Context context, String id) {
        JSONObject record = getRecord(context, id);
        if (record == null || !"completed".equals(record.optString("status"))) return null;
        File file = completedFile(context, record);
        return file.isFile() ? Uri.fromFile(file) : null;
    }

    static String getDownloadsJson(Context context) {
        List<JSONObject> records = new ArrayList<>();
        for (String id : preferences(context).getAll().keySet()) {
            JSONObject record = getRecord(context, id);
            if (record == null) continue;

            File part = partialFile(context, id);
            File complete = completedFile(context, record);
            String status = record.optString("status", "failed");
            long downloaded = "completed".equals(status)
                ? complete.length()
                : part.length();
            long total = record.optLong("totalBytes", -1);
            if (downloaded != record.optLong("downloadedBytes", 0)) {
                record = withProgress(record, downloaded, total);
                saveRecord(context, id, record);
            }

            try {
                JSONObject entry = new JSONObject();
                entry.put("downloadId", id);
                entry.put("managedBy", "moviefox");
                entry.put("title", record.optString("title", "Video"));
                entry.put("posterUrl", record.optString("posterUrl", ""));
                entry.put("qualityLabel", record.optString("qualityLabel", "MP4"));
                entry.put("status", "resume_requested".equals(status) ? "queued" : status);
                entry.put("downloadedBytes", downloaded);
                entry.put("totalBytes", total);
                entry.put("progress", total > 0
                    ? Math.min(100, (int) (downloaded * 100 / total))
                    : ("completed".equals(status) ? 100 : 0));
                entry.put("error", record.optString("error", ""));
                entry.put("url", "completed".equals(status) && complete.isFile()
                    ? Uri.fromFile(complete).toString()
                    : "");
                entry.put("createdAt", record.optLong("createdAt", 0));
                records.add(entry);
            } catch (JSONException error) {
                Log.e(TAG, "Unable to serialize download " + id, error);
            }
        }

        Collections.sort(records, Comparator.comparingLong(
            (JSONObject item) -> item.optLong("createdAt", 0)
        ).reversed());
        JSONArray result = new JSONArray();
        for (JSONObject record : records) result.put(record);
        return result.toString();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        executor = Executors.newSingleThreadExecutor();
        createNotificationChannel();
        recoverInterruptedDownloads();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForegroundCompat();
        processQueue();
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        if (executor != null) executor.shutdownNow();
        super.onDestroy();
    }

    private void processQueue() {
        if (!processing.compareAndSet(false, true)) return;
        executor.execute(() -> {
            try {
                JSONObject record;
                while ((record = nextQueuedRecord()) != null) {
                    download(record);
                }
            } finally {
                processing.set(false);
                if (nextQueuedRecord() != null) {
                    processQueue();
                } else {
                    stopWhenIdle();
                }
            }
        });
    }

    private JSONObject nextQueuedRecord() {
        List<JSONObject> records = new ArrayList<>();
        for (String id : preferences(this).getAll().keySet()) {
            JSONObject record = getRecord(this, id);
            if (record != null && "queued".equals(record.optString("status"))) {
                records.add(record);
            }
        }
        if (records.isEmpty()) return null;
        records.sort(Comparator.comparingLong(item -> item.optLong("createdAt", 0)));
        return records.get(0);
    }

    private void download(JSONObject originalRecord) {
        String id = originalRecord.optString("downloadId");
        File part = partialFile(this, id);
        if (!part.getParentFile().exists() && !part.getParentFile().mkdirs()) {
            fail(id, "Unable to create the downloads folder");
            return;
        }

        for (int attempt = 0; attempt < 2; attempt++) {
            JSONObject record = getRecord(this, id);
            if (record == null || !"queued".equals(record.optString("status"))) return;

            long offset = part.isFile() ? part.length() : 0;
            record = withProgress(record, offset, record.optLong("totalBytes", -1));
            setStatus(this, id, record, "downloading", "");

            Request.Builder requestBuilder = new Request.Builder()
                .url(record.optString("url"))
                .get();
            addHeaders(requestBuilder, record.optJSONObject("headers"));
            if (offset > 0) {
                requestBuilder.header("Range", "bytes=" + offset + "-");
                String etag = record.optString("etag", "");
                if (!etag.isEmpty()) requestBuilder.header("If-Range", etag);
            }

            Call call = httpClient.newCall(requestBuilder.build());
            synchronized (STATE_LOCK) {
                JSONObject latest = getRecord(this, id);
                if (latest == null || !"queued".equals(latest.optString("status"))) return;
                record = withProgress(latest, offset, latest.optLong("totalBytes", -1));
                setStatus(this, id, record, "downloading", "");
                ACTIVE_CALLS.put(id, call);
            }

            try (Response response = call.execute()) {
                if (response.code() == 416 && offset > 0) {
                    synchronized (STATE_LOCK) {
                        JSONObject current = getRecord(this, id);
                        if (current == null || !"downloading".equals(current.optString("status"))) {
                            return;
                        }
                        part.delete();
                        current.put("etag", "");
                        current.put("downloadedBytes", 0);
                        current.put("totalBytes", -1);
                        setStatus(this, id, current, "queued", "");
                    }
                    continue;
                }
                if (!response.isSuccessful()) {
                    throw new IOException("Download returned HTTP " + response.code());
                }

                ResponseBody body = response.body();
                if (body == null) throw new IOException("Download response was empty");
                boolean append = offset > 0 && response.code() == 206;
                if (offset > 0 && !append) offset = 0;
                long contentLength = body.contentLength();
                long total = contentLength < 0 ? -1 : offset + contentLength;

                JSONObject activeRecord = getRecord(this, id);
                if (activeRecord == null || !"downloading".equals(activeRecord.optString("status"))) {
                    return;
                }
                activeRecord.put("etag", response.header("ETag", activeRecord.optString("etag", "")));
                activeRecord.put("totalBytes", total);
                activeRecord.put("downloadedBytes", offset);
                saveRecord(this, id, activeRecord);
                updateNotification(activeRecord.optString("title", "Downloading"), offset, total);

                long downloaded = offset;
                long lastUpdate = System.currentTimeMillis();
                try (
                    InputStream input = body.byteStream();
                    FileOutputStream output = new FileOutputStream(part, append)
                ) {
                    byte[] buffer = new byte[64 * 1024];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        String status = currentStatus(id);
                        if (!"downloading".equals(status)) break;
                        output.write(buffer, 0, count);
                        downloaded += count;
                        long now = System.currentTimeMillis();
                        if (now - lastUpdate >= 500) {
                            persistProgress(id, downloaded, total);
                            updateNotification(activeRecord.optString("title", "Downloading"), downloaded, total);
                            lastUpdate = now;
                        }
                    }
                    output.flush();
                }

                String status = currentStatus(id);
                persistProgress(id, part.length(), total);
                if ("paused".equals(status)) return;
                if ("resume_requested".equals(status)) {
                    JSONObject pending = getRecord(this, id);
                    if (pending != null) setStatus(this, id, pending, "queued", "");
                    return;
                }
                if ("cancelling".equals(status)) {
                    deleteFiles(this, id, getRecord(this, id));
                    removeRecord(this, id);
                    return;
                }
                if (!"downloading".equals(status)) return;
                if (total > 0 && part.length() < total) {
                    throw new IOException("Download ended before the file was complete");
                }

                File destination = completedFile(this, activeRecord);
                if (destination.exists() && !destination.delete()) {
                    throw new IOException("Unable to replace the existing download");
                }
                if (!part.renameTo(destination)) {
                    throw new IOException("Unable to save the completed download");
                }
                JSONObject completed = getRecord(this, id);
                if (completed != null) {
                    completed.put("status", "completed");
                    completed.put("downloadedBytes", destination.length());
                    completed.put("totalBytes", destination.length());
                    completed.put("error", "");
                    saveRecord(this, id, completed);
                }
                updateNotification("Download complete", 1, 1);
                return;
            } catch (Exception error) {
                handleDownloadError(id, part, error);
                return;
            } finally {
                ACTIVE_CALLS.remove(id, call);
            }
        }
        fail(id, "Unable to resume download from the server");
    }

    private void handleDownloadError(String id, File part, Exception error) {
        JSONObject record = getRecord(this, id);
        if (record == null) {
            part.delete();
            return;
        }

        String status = record.optString("status", "");
        if ("paused".equals(status)) {
            persistProgress(id, part.length(), record.optLong("totalBytes", -1));
            return;
        }
        if ("resume_requested".equals(status)) {
            record = withProgress(record, part.length(), record.optLong("totalBytes", -1));
            setStatus(this, id, record, "queued", "");
            return;
        }
        if ("cancelling".equals(status)) {
            deleteFiles(this, id, record);
            removeRecord(this, id);
            return;
        }

        Log.e(TAG, "Download failed: " + id, error);
        record = withProgress(record, part.length(), record.optLong("totalBytes", -1));
        setStatus(this, id, record, "failed", error.getMessage());
    }

    private void fail(String id, String message) {
        JSONObject record = getRecord(this, id);
        if (record != null) setStatus(this, id, record, "failed", message);
    }

    private void persistProgress(String id, long downloaded, long total) {
        JSONObject record = getRecord(this, id);
        if (record == null) return;
        record = withProgress(record, downloaded, total);
        saveRecord(this, id, record);
    }

    private String currentStatus(String id) {
        JSONObject record = getRecord(this, id);
        return record == null ? "" : record.optString("status", "");
    }

    private void recoverInterruptedDownloads() {
        for (String id : preferences(this).getAll().keySet()) {
            JSONObject record = getRecord(this, id);
            if (record == null) continue;
            String status = record.optString("status", "");
            if ("downloading".equals(status) || "resume_requested".equals(status)) {
                record = withProgress(
                    record,
                    partialFile(this, id).length(),
                    record.optLong("totalBytes", -1)
                );
                setStatus(this, id, record, "queued", "");
            } else if ("cancelling".equals(status)) {
                deleteFiles(this, id, record);
                removeRecord(this, id);
            }
        }
    }

    private void stopWhenIdle() {
        new android.os.Handler(getMainLooper()).post(() -> {
            if (processing.get() || nextQueuedRecord() != null || !ACTIVE_CALLS.isEmpty()) return;
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
        });
    }

    private void startForegroundCompat() {
        Notification notification = buildNotification("Preparing downloads", 0, -1);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            );
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel channel = new NotificationChannel(
            CHANNEL_ID,
            "Moviefox downloads",
            NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription("Shows progress for Moviefox video downloads");
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }

    private void updateNotification(String title, long downloaded, long total) {
        NotificationManager manager = (NotificationManager) getSystemService(
            Context.NOTIFICATION_SERVICE
        );
        manager.notify(NOTIFICATION_ID, buildNotification(title, downloaded, total));
    }

    private Notification buildNotification(String title, long downloaded, long total) {
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this);
        builder
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Moviefox downloads")
            .setContentText(title)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setOngoing(true)
            .setOnlyAlertOnce(true);
        if (total > 0) {
            builder.setProgress(100, (int) Math.min(100, downloaded * 100 / total), false);
        } else {
            builder.setProgress(0, 0, true);
        }
        return builder.build();
    }

    private static void addHeaders(Request.Builder builder, JSONObject headers) {
        if (headers == null) return;
        JSONArray names = headers.names();
        if (names == null) return;
        for (int i = 0; i < names.length(); i++) {
            String name = names.optString(i);
            if (
                "range".equalsIgnoreCase(name) ||
                "if-range".equalsIgnoreCase(name) ||
                "host".equalsIgnoreCase(name) ||
                "content-length".equalsIgnoreCase(name)
            ) {
                continue;
            }
            String value = headers.optString(name, "");
            if (!name.isEmpty() && !value.isEmpty()) builder.header(name, value);
        }
    }

    private static JSONObject withProgress(JSONObject record, long downloaded, long total) {
        try {
            record.put("downloadedBytes", downloaded);
            record.put("totalBytes", total);
        } catch (JSONException error) {
            Log.e(TAG, "Unable to update download progress", error);
        }
        return record;
    }

    private static void setStatus(
        Context context,
        String id,
        JSONObject record,
        String status,
        String error
    ) {
        try {
            record.put("status", status);
            record.put("error", error == null ? "" : error);
            saveRecord(context, id, record);
        } catch (JSONException jsonError) {
            Log.e(TAG, "Unable to update download state " + id, jsonError);
        }
    }

    private static JSONObject getRecord(Context context, String id) {
        String value = preferences(context).getString(id, null);
        if (value == null) return null;
        try {
            return new JSONObject(value);
        } catch (JSONException error) {
            Log.e(TAG, "Invalid download record " + id, error);
            return null;
        }
    }

    private static void saveRecord(Context context, String id, JSONObject record) {
        preferences(context).edit().putString(id, record.toString()).apply();
    }

    private static void removeRecord(Context context, String id) {
        preferences(context).edit().remove(id).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static File downloadDirectory(Context context) {
        File root = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES);
        if (root == null) root = new File(context.getFilesDir(), "Movies");
        return new File(root, "Moviefox");
    }

    private static File partialFile(Context context, String id) {
        return new File(downloadDirectory(context), id + ".part");
    }

    private static File completedFile(Context context, JSONObject record) {
        return new File(
            downloadDirectory(context),
            record.optString("fileName", "Moviefox_video.mp4")
        );
    }

    private static void deleteFiles(Context context, String id, JSONObject record) {
        partialFile(context, id).delete();
        if (record != null) completedFile(context, record).delete();
    }

    private static void startService(Context context) {
        Intent intent = new Intent(context, MoviefoxDownloadService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }
}
