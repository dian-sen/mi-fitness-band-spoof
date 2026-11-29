package io.github.mifitness.bandspoof;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;

/** Publishes only an already downloaded, retained resource; never makes a network request. */
final class DownloadedResourceExport {
    static final String FOLDER = "MiFitness-DownloadOnly";
    static final String RELATIVE_PATH = Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER + "/";

    private DownloadedResourceExport() {}

    static void publish(Context context, DownloadedResourceStore.Resource resource) throws IOException {
        if (Build.VERSION.SDK_INT >= 29) {
            publishScoped(context.getContentResolver(), resource);
            return;
        }
        if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            throw new IOException("Storage permission unavailable; private copy retained");
        }
        File directory = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), FOLDER);
        DownloadedResourceStore publicStore = new DownloadedResourceStore(directory,
                Collections.singletonList(resource.file.getParentFile()));
        DownloadedResourceStore.Resource published = publicStore.preserve(resource.file.getAbsolutePath());
        if (!resource.sha256.equals(published.sha256)) {
            throw new IOException("Published resource failed integrity check");
        }
    }

    private static void publishScoped(ContentResolver resolver,
                                      DownloadedResourceStore.Resource resource) throws IOException {
        Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
        String displayName = resource.file.getName();
        // Only query our exact content-addressed name in the dedicated download folder.
        try (Cursor existing = resolver.query(collection,
                new String[] {MediaStore.MediaColumns._ID},
                MediaStore.MediaColumns.DISPLAY_NAME + "=? AND "
                        + MediaStore.MediaColumns.RELATIVE_PATH + "=? AND "
                        + MediaStore.MediaColumns.IS_PENDING + "=0",
                new String[] {displayName, RELATIVE_PATH}, null)) {
            if (existing != null && existing.moveToFirst()) {
                Uri existingUri = ContentUris.withAppendedId(collection, existing.getLong(0));
                try (InputStream input = resolver.openInputStream(existingUri)) {
                    if (input != null && matches(input, resource)) return;
                }
                throw new IOException("Existing download differs; refusing to overwrite it");
            }
        } catch (RuntimeException failure) {
            throw new IOException("Cannot inspect owned download entries", failure);
        }
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
        values.put(MediaStore.MediaColumns.MIME_TYPE,
                ".zip".equals(resource.extension) ? "application/zip" : "application/octet-stream");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, RELATIVE_PATH);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri created;
        try {
            created = resolver.insert(collection, values);
        } catch (RuntimeException failure) {
            throw new IOException("Cannot create download entry; private copy retained", failure);
        }
        if (created == null) throw new IOException("Download entry unavailable; private copy retained");
        boolean complete = false;
        try {
            MessageDigest digest = newDigest();
            long bytes = 0;
            try (FileInputStream input = new FileInputStream(resource.file);
                 OutputStream output = resolver.openOutputStream(created, "w")) {
                if (output == null) throw new IOException("Download output unavailable");
                byte[] chunk = new byte[32768];
                int count;
                while ((count = input.read(chunk)) != -1) {
                    bytes += count;
                    if (bytes > resource.bytes || bytes > DownloadedResourceStore.MAX_BYTES) {
                        throw new IOException("Retained resource changed during export");
                    }
                    digest.update(chunk, 0, count);
                    output.write(chunk, 0, count);
                }
                output.flush();
            }
            if (bytes != resource.bytes || !resource.sha256.equals(hex(digest.digest()))) {
                throw new IOException("Exported resource failed integrity check");
            }
            ContentValues finished = new ContentValues();
            finished.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (resolver.update(created, finished, null, null) != 1) {
                throw new IOException("Cannot complete download entry");
            }
            complete = true;
        } catch (RuntimeException failure) {
            throw new IOException("Resource export unavailable; private copy retained", failure);
        } finally {
            if (!complete) {
                // This URI came from our own insert above; never delete a pre-existing user file.
                try { resolver.delete(created, null, null); }
                catch (RuntimeException ignored) { /* The verified private copy remains available. */ }
            }
        }
    }

    private static boolean matches(InputStream input,
                                   DownloadedResourceStore.Resource resource) throws IOException {
        MessageDigest digest = newDigest();
        long bytes = 0;
        byte[] chunk = new byte[32768];
        int count;
        while ((count = input.read(chunk)) != -1) {
            bytes += count;
            if (bytes > resource.bytes || bytes > DownloadedResourceStore.MAX_BYTES) return false;
            digest.update(chunk, 0, count);
        }
        return bytes == resource.bytes && resource.sha256.equals(hex(digest.digest()));
    }

    private static MessageDigest newDigest() throws IOException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException impossible) {
            throw new IOException("SHA-256 unavailable", impossible);
        }
    }

    private static String hex(byte[] digest) {
        StringBuilder result = new StringBuilder(64);
        for (byte value : digest) {
            result.append(Character.forDigit((value >>> 4) & 15, 16));
            result.append(Character.forDigit(value & 15, 16));
        }
        return result.toString();
    }
}
