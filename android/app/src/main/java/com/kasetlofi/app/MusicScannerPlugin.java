package com.kasetlofi.app;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Memindai koleksi musik di perangkat Android lewat MediaStore
 * (tanpa upload / pemilih file).
 */
@CapacitorPlugin(
    name = "MusicScanner",
    permissions = {
        @Permission(alias = "audio", strings = { Manifest.permission.READ_MEDIA_AUDIO }),
        @Permission(alias = "storage", strings = { Manifest.permission.READ_EXTERNAL_STORAGE })
    }
)
public class MusicScannerPlugin extends Plugin {

    private static final String AUDIO_PERMISSION_ALIAS = "audio";
    private static final String STORAGE_PERMISSION_ALIAS = "storage";

    private String currentPermissionAlias() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            ? AUDIO_PERMISSION_ALIAS
            : STORAGE_PERMISSION_ALIAS;
    }

    @PluginMethod
    public void scan(PluginCall call) {
        String alias = currentPermissionAlias();
        if (getPermissionState(alias) != PermissionState.GRANTED) {
            requestPermissionForAlias(alias, call, "permissionCallback");
            return;
        }
        scanMusic(call);
    }

    @PermissionCallback
    private void permissionCallback(PluginCall call) {
        if (getPermissionState(currentPermissionAlias()) == PermissionState.GRANTED) {
            scanMusic(call);
        } else {
            call.reject("Izin membaca musik di HP ditolak. Aktifkan izin Audio/Media di pengaturan aplikasi.");
        }
    }

    @SuppressWarnings("deprecation")
    private void scanMusic(PluginCall call) {
        ContentResolver resolver = getContext().getContentResolver();
        Uri collection = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            ? MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            : MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

        boolean hasRelativePath = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
        List<String> columns = new ArrayList<>();
        columns.add(MediaStore.Audio.Media._ID);
        columns.add(MediaStore.Audio.Media.TITLE);
        columns.add(MediaStore.Audio.Media.ARTIST);
        columns.add(MediaStore.Audio.Media.ALBUM);
        columns.add(MediaStore.Audio.Media.DURATION);
        columns.add(MediaStore.Audio.Media.DISPLAY_NAME);
        columns.add(hasRelativePath ? MediaStore.Audio.Media.RELATIVE_PATH : MediaStore.Audio.Media.DATA);

        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";
        String sortOrder = MediaStore.Audio.Media.TITLE + " COLLATE NOCASE ASC";

        JSArray results = new JSArray();
        try (Cursor cursor = resolver.query(collection, columns.toArray(new String[0]), selection, null, sortOrder)) {
            if (cursor != null) {
                int idIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int titleIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int artistIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int albumIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
                int durationIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                int nameIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME);
                int folderIdx = cursor.getColumnIndexOrThrow(
                    hasRelativePath ? MediaStore.Audio.Media.RELATIVE_PATH : MediaStore.Audio.Media.DATA
                );

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idIdx);
                    String displayName = cursor.getString(nameIdx);
                    String title = cursor.getString(titleIdx);
                    String artist = cursor.getString(artistIdx);
                    String album = cursor.getString(albumIdx);
                    long durationMs = cursor.getLong(durationIdx);
                    String folderValue = cursor.getString(folderIdx);

                    if (title == null || title.trim().isEmpty()) {
                        title = stripExtension(displayName);
                    }
                    if (artist == null || artist.trim().isEmpty() || MediaStore.UNKNOWN_STRING.equals(artist)) {
                        artist = "Artis Tidak Dikenal";
                    }

                    String folder = hasRelativePath
                        ? normalizeRelativePath(folderValue)
                        : parentFolderName(folderValue);

                    JSObject item = new JSObject();
                    item.put("id", id);
                    item.put("title", title != null ? title.trim() : "Lagu Tanpa Judul");
                    item.put("artist", artist.trim());
                    item.put("album", album != null ? album : "");
                    item.put("folder", folder);
                    item.put("duration", Math.max(0, durationMs) / 1000.0);
                    item.put("contentUri", ContentUris.withAppendedId(collection, id).toString());
                    item.put("fileName", displayName != null ? displayName : "");
                    results.put(item);
                }
            }
        } catch (SecurityException e) {
            call.reject("Tidak punya izin untuk membaca musik di HP.", e);
            return;
        } catch (Exception e) {
            call.reject("Gagal memindai musik di HP: " + e.getMessage(), e);
            return;
        }

        JSObject result = new JSObject();
        result.put("tracks", results);
        result.put("count", results.length());
        call.resolve(result);
    }

    private static String normalizeRelativePath(String relativePath) {
        if (relativePath == null) return "";
        String folder = relativePath.replace('\\', '/');
        int start = 0;
        int end = folder.length();
        while (start < end && folder.charAt(start) == '/') start++;
        while (end > start && folder.charAt(end - 1) == '/') end--;
        return folder.substring(start, end);
    }

    private static String parentFolderName(String filePath) {
        if (filePath == null) return "";
        File parent = new File(filePath).getParentFile();
        return parent != null && parent.getName() != null ? parent.getName() : "";
    }

    private static String stripExtension(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        String base = dot > 0 ? fileName.substring(0, dot) : fileName;
        return base.replace('_', ' ').replace('-', ' ').trim();
    }
}
