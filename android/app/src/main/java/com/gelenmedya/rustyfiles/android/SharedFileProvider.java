package com.gelenmedya.rustyfiles.android;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SharedFileProvider extends ContentProvider {
    public static Uri uriForFile(Context context, File file) throws IOException {
        return new Uri.Builder()
            .scheme("content")
            .authority(context.getPackageName() + ".files")
            .appendPath("file")
            .appendQueryParameter("path", file.getCanonicalPath())
            .build();
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public String getType(Uri uri) {
        File file = resolveFile(uri);
        String extension = MimeTypeMap.getFileExtensionFromUrl(file.getName());
        if ("apk".equalsIgnoreCase(extension)) {
            return "application/vnd.android.package-archive";
        }
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(
            extension.toLowerCase(Locale.ROOT)
        );
        return mimeType == null ? "application/octet-stream" : mimeType;
    }

    @Override
    public Cursor query(
        Uri uri,
        String[] projection,
        String selection,
        String[] selectionArgs,
        String sortOrder
    ) {
        File file = resolveFile(uri);
        String[] columns = projection == null
            ? new String[] { OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE }
            : projection;
        MatrixCursor cursor = new MatrixCursor(columns, 1);
        Object[] row = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) {
                row[i] = file.getName();
            } else if (OpenableColumns.SIZE.equals(columns[i])) {
                row[i] = file.length();
            }
        }
        cursor.addRow(row);
        return cursor;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) {
            throw new FileNotFoundException("Files may only be opened for reading");
        }
        File file = resolveFile(uri);
        if (!file.isFile() || !file.canRead()) {
            throw new FileNotFoundException("The shared item is not a readable file");
        }
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read-only provider");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only provider");
    }

    @Override
    public int update(
        Uri uri,
        ContentValues values,
        String selection,
        String[] selectionArgs
    ) {
        throw new UnsupportedOperationException("Read-only provider");
    }

    private File resolveFile(Uri uri) {
        String path = uri.getQueryParameter("path");
        if (path == null) {
            throw new IllegalArgumentException("Missing shared file path");
        }
        try {
            File file = new File(path).getCanonicalFile();
            if (!isInSharedVolume(file)) {
                throw new IllegalArgumentException("Path is outside shared storage");
            }
            return file;
        } catch (IOException exception) {
            throw new IllegalArgumentException("Invalid shared file path", exception);
        }
    }

    private boolean isInSharedVolume(File file) throws IOException {
        File cache = getContext().getCacheDir().getCanonicalFile();
        String cachePath = cache.getPath() + File.separator;
        if (file.getPath().equals(cache.getPath()) || file.getPath().startsWith(cachePath)) {
            return true;
        }
        List<File> roots = new ArrayList<>();
        roots.add(Environment.getExternalStorageDirectory().getCanonicalFile());
        File[] appDirectories = getContext().getExternalFilesDirs(null);
        if (appDirectories != null) {
            for (File appDirectory : appDirectories) {
                if (appDirectory == null) {
                    continue;
                }
                File root = appDirectory;
                for (int level = 0; level < 4 && root != null; level++) {
                    root = root.getParentFile();
                }
                if (root != null) {
                    roots.add(root.getCanonicalFile());
                }
            }
        }
        for (File root : roots) {
            String rootPath = root.getPath() + File.separator;
            if (file.getPath().equals(root.getPath()) || file.getPath().startsWith(rootPath)) {
                return true;
            }
        }
        return false;
    }
}
