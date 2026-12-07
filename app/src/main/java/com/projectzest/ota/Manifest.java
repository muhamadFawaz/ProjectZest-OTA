/*
 * Copyright (C) 2026 ProjectZest
 * SPDX-License-Identifier: Apache-2.0
 */
package com.projectzest.ota;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Downloads and parses the update manifest ({"response":[ ... ]}). */
final class Manifest {
    static final class Result {
        final List<UpdateEntry> entries;
        final List<String> skipped;

        Result(List<UpdateEntry> entries, List<String> skipped) {
            this.entries = entries;
            this.skipped = skipped;
        }
    }

    private static final int MAX_BYTES = 5 * 1024 * 1024;

    static Result fetch(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("Cache-Control", "no-cache");
        c.setRequestProperty("User-Agent", "ProjectZest-OTA/" + BuildConfig.VERSION_NAME);
        try {
            int code = c.getResponseCode();
            if (code != 200) {
                throw new IOException("HTTP " + code + " from manifest URL");
            }
            String body = readAll(c.getInputStream());
            return parse(body);
        } finally {
            c.disconnect();
        }
    }

    static Result parse(String body) throws Exception {
        JSONObject root = new JSONObject(body);
        JSONArray arr = root.getJSONArray("response");
        List<UpdateEntry> out = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            try {
                out.add(UpdateEntry.fromJson(arr.getJSONObject(i)));
            } catch (Exception e) {
                skipped.add("entry " + i + ": " + e.getMessage());
            }
        }
        Collections.sort(out, (a, b) -> Long.compare(b.datetime, a.datetime));
        return new Result(out, skipped);
    }

    private static String readAll(InputStream in) throws IOException {
        try (InputStream is = in) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
                if (bos.size() > MAX_BYTES) {
                    throw new IOException("Manifest too large");
                }
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
