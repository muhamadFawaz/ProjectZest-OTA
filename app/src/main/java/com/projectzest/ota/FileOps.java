/*
 * Copyright (C) 2026 ProjectZest
 * SPDX-License-Identifier: Apache-2.0
 */
package com.projectzest.ota;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;

final class FileOps {
    interface Progress {
        void onProgress(int percent);
    }

    static String sha256(File f, Progress p) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        long total = f.length();
        long done = 0;
        int last = -1;
        try (InputStream in = new FileInputStream(f)) {
            byte[] buf = new byte[1 << 20];
            int n;
            while ((n = in.read(buf)) > 0) {
                md.update(buf, 0, n);
                done += n;
                if (p != null && total > 0) {
                    int pct = (int) (done * 100 / total);
                    if (pct != last) {
                        last = pct;
                        p.onProgress(pct);
                    }
                }
            }
        }
        byte[] d = md.digest();
        StringBuilder sb = new StringBuilder(64);
        for (byte b : d) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /** Copies the file to Downloads/ProjectZest through MediaStore. Returns a display path. */
    static String exportToDownloads(ContentResolver cr, File src, Progress p) throws IOException {
        ContentValues v = new ContentValues();
        v.put(MediaStore.MediaColumns.DISPLAY_NAME, src.getName());
        v.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
        v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ProjectZest");
        Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
        if (uri == null) {
            throw new IOException("MediaStore insert failed");
        }
        long total = src.length();
        long done = 0;
        int last = -1;
        try (InputStream in = new FileInputStream(src); OutputStream out = cr.openOutputStream(uri)) {
            if (out == null) {
                throw new IOException("Cannot open output stream");
            }
            byte[] buf = new byte[1 << 20];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                done += n;
                if (p != null && total > 0) {
                    int pct = (int) (done * 100 / total);
                    if (pct != last) {
                        last = pct;
                        p.onProgress(pct);
                    }
                }
            }
        } catch (IOException e) {
            cr.delete(uri, null, null);
            throw e;
        }
        return "Download/ProjectZest/" + src.getName();
    }
}
