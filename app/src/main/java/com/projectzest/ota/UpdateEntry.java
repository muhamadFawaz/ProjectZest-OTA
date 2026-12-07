/*
 * Copyright (C) 2026 ProjectZest
 * SPDX-License-Identifier: Apache-2.0
 */
package com.projectzest.ota;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * One release entry. Field names follow UN1CA's scripts/generate_ota_manifest.sh:
 * datetime, device, filename, id, patch, size, urls, version, incremental.
 * "sha256" and "changelog" are optional ProjectZest extensions.
 */
final class UpdateEntry {
    private static final Pattern HEX64 = Pattern.compile("^[0-9a-f]{64}$");

    final String raw;
    final long datetime;
    final String device;
    final String filename;
    final String id;
    final String patch;
    final long size;
    final List<String> urls;
    final String version;
    final String incremental;
    final String sha256;
    final String changelog;

    private UpdateEntry(JSONObject o) throws JSONException {
        raw = o.toString();
        filename = o.getString("filename").trim();
        if (filename.isEmpty() || filename.contains("/") || filename.contains("\\")
                || filename.contains("..") || !filename.toLowerCase(Locale.ROOT).endsWith(".zip")) {
            throw new JSONException("unsafe or non-zip filename: " + filename);
        }
        datetime = o.optLong("datetime", 0);
        device = o.optString("device", "");
        id = o.optString("id", "");
        patch = o.optString("patch", "");
        size = o.optLong("size", 0);
        version = o.optString("version", "");
        Object inc = o.opt("incremental");
        incremental = (inc == null || inc == JSONObject.NULL) ? "" : String.valueOf(inc);
        changelog = o.optString("changelog", "");

        String hash = o.optString("sha256", "").trim().toLowerCase(Locale.ROOT);
        if (!hash.isEmpty() && !HEX64.matcher(hash).matches()) {
            throw new JSONException("malformed sha256 for " + filename);
        }
        sha256 = hash;

        List<String> list = new ArrayList<>();
        JSONArray arr = o.optJSONArray("urls");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                addUrl(list, arr.optString(i, ""));
            }
        } else if (o.has("url")) {
            addUrl(list, o.optString("url", ""));
        }
        if (list.isEmpty()) {
            throw new JSONException("no usable https URL for " + filename);
        }
        urls = list;
    }

    /** Only https URLs; the template placeholder INSERTURLHERE is rejected. */
    private static void addUrl(List<String> out, String u) {
        u = u.trim();
        if (u.startsWith("https://") && !u.contains("INSERTURLHERE")) {
            out.add(u);
        }
    }

    static UpdateEntry fromJson(JSONObject o) throws JSONException {
        return new UpdateEntry(o);
    }

    /**
     * In UN1CA's build_info.txt "incremental" is the timestamp of the source build an incremental
     * package applies to, or 0 for a full package. Returns 0 for full/unknown.
     */
    long incrementalSource() {
        try {
            return Long.parseLong(incremental.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    /** Newer = higher version, or same version with a later build timestamp. */
    boolean isNewerThan(DeviceInfo dev) {
        if (!dev.romPropsReadable()) {
            return false;
        }
        int c = compareVersions(version, dev.unicaVersion);
        if (c != 0) {
            return c > 0;
        }
        return dev.unicaTimestamp > 0 && datetime > dev.unicaTimestamp;
    }

    static int compareVersions(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int x = i < pa.length ? leadingInt(pa[i]) : 0;
            int y = i < pb.length ? leadingInt(pb[i]) : 0;
            if (x != y) {
                return Integer.compare(x, y);
            }
        }
        return 0;
    }

    private static int leadingInt(String s) {
        int i = 0;
        while (i < s.length() && Character.isDigit(s.charAt(i))) {
            i++;
        }
        if (i == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(s.substring(0, i));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
