package com.gelenmedya.rustyfiles.android;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class NativeArchive {
    interface ProgressListener {
        void onProgress(long doneBytes, long totalBytes, String current);
    }

    static {
        System.loadLibrary("rf_archive_jni");
    }

    private NativeArchive() {}

    static JSONArray list(String path) throws IOException {
        JSONObject response = parseResponse(nativeList(path));
        if (!response.optBoolean("ok")) {
            throw new IOException(response.optString("error", "Could not read archive"));
        }
        JSONArray entries = response.optJSONArray("entries");
        if (entries == null) {
            throw new IOException("Archive engine returned no member list");
        }
        return entries;
    }

    static JSONObject extract(
        String archivePath,
        String destinationPath,
        ProgressListener listener,
        AtomicBoolean cancelled
    ) throws IOException {
        return extract(archivePath, destinationPath, "", listener, cancelled);
    }

    static JSONObject extractMember(
        String archivePath,
        String destinationPath,
        String memberPath
    ) throws IOException {
        return extract(archivePath, destinationPath, memberPath,
            (doneBytes, totalBytes, current) -> {}, new AtomicBoolean());
    }

    private static JSONObject extract(
        String archivePath,
        String destinationPath,
        String memberPath,
        ProgressListener listener,
        AtomicBoolean cancelled
    ) throws IOException {
        JSONObject response = parseResponse(nativeExtract(
            archivePath, destinationPath, memberPath, listener, cancelled
        ));
        if (!response.optBoolean("ok")) {
            throw new IOException(response.optString("error", "Could not extract archive"));
        }
        return response;
    }

    private static JSONObject parseResponse(String response) throws IOException {
        try {
            return new JSONObject(response);
        } catch (JSONException exception) {
            throw new IOException("Archive engine returned an invalid response", exception);
        }
    }

    private static native String nativeList(String path);

    private static native String nativeExtract(
        String archivePath,
        String destinationPath,
        String memberPath,
        ProgressListener listener,
        AtomicBoolean cancelled
    );
}
