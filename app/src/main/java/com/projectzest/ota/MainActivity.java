/*
 * Copyright (C) 2026 ProjectZest
 * SPDX-License-Identifier: Apache-2.0
 */
package com.projectzest.ota;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.File;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Minimal ProjectZest OTA updater: check manifest, list releases, download (DownloadManager),
 * verify SHA-256, copy to Downloads for manual recovery installation. No automatic flashing.
 */
public class MainActivity extends Activity {

    private static final String INSTRUCTIONS =
            "Manual installation (this app does NOT flash anything):\n"
            + "1. Back up your data first.\n"
            + "2. Download and verify a release above, then tap \"Copy to Downloads\".\n"
            + "3. Reboot to your custom recovery and install the ZIP from Download/ProjectZest "
            + "(or use the recovery's ADB sideload).\n"
            + "4. Follow the ProjectZest installation notes for your device. The required "
            + "recovery and install method have not been verified by this app.";

    private enum Phase { IDLE, DOWNLOADING, VERIFYING, READY, EXPORTING }

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private SharedPreferences prefs;
    private DownloadManager dm;
    private DeviceInfo dev;

    private List<UpdateEntry> entries = new ArrayList<>();
    private Phase phase = Phase.IDLE;
    private UpdateEntry active;
    private long dlId = -1;
    private int urlIndex = 0;
    private File readyFile;

    private TextView tvStatus;
    private TextView tvProgress;
    private ProgressBar progress;
    private Button btnCheck;
    private Button btnExport;
    private LinearLayout listBox;

    private final Runnable pollTask = this::pollOnce;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("ota", MODE_PRIVATE);
        dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        dev = DeviceInfo.read();
        buildUi();
        restoreState();
        checkForUpdates();
    }

    @Override
    protected void onDestroy() {
        ui.removeCallbacksAndMessages(null);
        io.shutdown();
        super.onDestroy();
    }

    // ---------------------------------------------------------------- UI

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private TextView text(String s, boolean mono) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setPadding(0, dp(4), 0, dp(4));
        if (mono) {
            t.setTypeface(Typeface.MONOSPACE);
            t.setTextSize(12);
        }
        return t;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView title = text("ProjectZest OTA", false);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        root.addView(text(dev.describe(), true));
        if (!dev.romPropsReadable()) {
            root.addView(text("WARNING: ro.unica.* properties could not be read, so \"newer\" "
                    + "cannot be determined. Releases are still listed.", false));
        }

        btnCheck = new Button(this);
        btnCheck.setText("Check for updates");
        btnCheck.setOnClickListener(v -> checkForUpdates());
        root.addView(btnCheck);

        tvStatus = text("", false);
        root.addView(tvStatus);

        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        root.addView(progress);

        tvProgress = text("", false);
        root.addView(tvProgress);

        btnExport = new Button(this);
        btnExport.setText("Copy to Downloads");
        btnExport.setVisibility(View.GONE);
        btnExport.setOnClickListener(v -> exportReady());
        root.addView(btnExport);

        root.addView(text(INSTRUCTIONS, false));
        root.addView(text("Manifest: " + BuildConfig.MANIFEST_URL, true));

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private void setStatus(String s) {
        tvStatus.setText(s);
    }

    private void setProgress(int pct, String label) {
        progress.setVisibility(View.VISIBLE);
        progress.setIndeterminate(pct < 0);
        if (pct >= 0) {
            progress.setProgress(pct);
        }
        tvProgress.setText(label);
    }

    private void hideProgress() {
        progress.setVisibility(View.GONE);
        tvProgress.setText("");
    }

    private boolean busy() {
        return phase == Phase.DOWNLOADING || phase == Phase.VERIFYING || phase == Phase.EXPORTING;
    }

    private void renderList() {
        listBox.removeAllViews();
        btnExport.setVisibility(phase == Phase.READY && readyFile != null && readyFile.exists()
                ? View.VISIBLE : View.GONE);
        if (entries.isEmpty()) {
            listBox.addView(text("No releases available.", false));
            return;
        }
        DateFormat df = DateFormat.getDateTimeInstance();
        for (final UpdateEntry e : entries) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(0, dp(12), 0, dp(12));

            StringBuilder sb = new StringBuilder();
            sb.append("Version ").append(e.version.isEmpty() ? "?" : e.version);
            if (e.isNewerThan(dev)) {
                sb.append("  [NEWER]");
            }
            sb.append("\nBuilt: ").append(e.datetime > 0 ? df.format(new Date(e.datetime * 1000L)) : "unknown");
            if (!e.patch.isEmpty()) {
                sb.append("\nSecurity patch: ").append(e.patch);
            }
            sb.append("\nFile: ").append(e.filename);
            if (e.size > 0) {
                sb.append(" (").append(Formatter.formatFileSize(this, e.size)).append(")");
            }
            sb.append("\nSHA-256: ").append(e.sha256.isEmpty() ? "NOT PROVIDED in manifest" : "provided");
            if (!e.device.isEmpty() && !dev.unicaDevice.isEmpty()
                    && !e.device.equalsIgnoreCase(dev.unicaDevice)) {
                sb.append("\nWARNING: built for device '").append(e.device)
                        .append("' but this device reports '").append(dev.unicaDevice).append("'.");
            }
            boolean applicable = true;
            long src = e.incrementalSource();
            if (src > 0) {
                sb.append("\nIncremental package: requires installed build timestamp ").append(src);
                if (dev.unicaTimestamp > 0 && dev.unicaTimestamp != src) {
                    sb.append("\nNot applicable: installed build timestamp is ").append(dev.unicaTimestamp);
                    applicable = false;
                }
            }
            if (!e.changelog.isEmpty()) {
                sb.append("\n\nChangelog:\n").append(e.changelog);
            }
            card.addView(text(sb.toString(), false));

            Button b = new Button(this);
            b.setText("Download");
            b.setEnabled(!busy() && applicable);
            b.setOnClickListener(v -> startDownload(e, 0));
            card.addView(b);
            listBox.addView(card);
        }
    }

    // ---------------------------------------------------------------- manifest

    private void checkForUpdates() {
        btnCheck.setEnabled(false);
        setStatus("Checking for updates...");
        io.execute(() -> {
            try {
                final Manifest.Result r = Manifest.fetch(BuildConfig.MANIFEST_URL);
                ui.post(() -> {
                    entries = r.entries;
                    String s = entries.size() + " release(s) found.";
                    if (!r.skipped.isEmpty()) {
                        s += " Skipped " + r.skipped.size() + " invalid entr"
                                + (r.skipped.size() == 1 ? "y" : "ies") + ": " + r.skipped.get(0);
                    }
                    setStatus(s);
                    btnCheck.setEnabled(true);
                    renderList();
                });
            } catch (final Exception e) {
                ui.post(() -> {
                    setStatus("Update check failed: " + e);
                    btnCheck.setEnabled(true);
                    renderList();
                });
            }
        });
    }

    // ---------------------------------------------------------------- download

    private File targetDir() {
        return getExternalFilesDir(null);
    }

    private void startDownload(UpdateEntry e, int idx) {
        File dir = targetDir();
        if (dir == null) {
            setStatus("External app storage is unavailable.");
            return;
        }
        if (e.size > 0 && dir.getUsableSpace() < e.size) {
            setStatus("Not enough free space: need " + Formatter.formatFileSize(this, e.size)
                    + ", have " + Formatter.formatFileSize(this, dir.getUsableSpace()) + ".");
            return;
        }
        File target = new File(dir, e.filename);
        if (target.exists() && !target.delete()) {
            setStatus("Could not remove the old file " + e.filename);
            return;
        }
        try {
            DownloadManager.Request r = new DownloadManager.Request(Uri.parse(e.urls.get(idx)));
            r.setTitle("ProjectZest " + e.version);
            r.setDescription(e.filename);
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalFilesDir(this, null, e.filename);
            dlId = dm.enqueue(r);
        } catch (Exception ex) {
            setStatus("Could not start download: " + ex);
            return;
        }
        active = e;
        urlIndex = idx;
        readyFile = null;
        phase = Phase.DOWNLOADING;
        prefs.edit().putLong("dl_id", dlId).putInt("dl_idx", idx)
                .putString("dl_entry", e.raw).remove("ready_name").apply();
        setStatus("Downloading " + e.filename + " (source " + (idx + 1) + " of " + e.urls.size() + ")");
        setProgress(-1, "Starting...");
        renderList();
        ui.removeCallbacks(pollTask);
        ui.post(pollTask);
    }

    private void pollOnce() {
        if (phase != Phase.DOWNLOADING || active == null) {
            return;
        }
        Cursor c = dm.query(new DownloadManager.Query().setFilterById(dlId));
        try {
            if (c == null || !c.moveToFirst()) {
                downloadFailed("download record not found (cancelled?)");
                return;
            }
            int st = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            long got = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
            long tot = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
            int reason = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
            if (st == DownloadManager.STATUS_SUCCESSFUL) {
                onDownloaded();
            } else if (st == DownloadManager.STATUS_FAILED) {
                downloadFailed("DownloadManager error " + reason);
            } else {
                long total = tot > 0 ? tot : active.size;
                String label = Formatter.formatFileSize(this, got)
                        + (total > 0 ? " / " + Formatter.formatFileSize(this, total) : "");
                if (st == DownloadManager.STATUS_PAUSED) {
                    label += " (paused, reason " + reason + ")";
                }
                setProgress(total > 0 ? (int) (got * 100 / total) : -1, label);
                ui.postDelayed(pollTask, 1000);
            }
        } finally {
            if (c != null) {
                c.close();
            }
        }
    }

    private void downloadFailed(String why) {
        UpdateEntry e = active;
        phase = Phase.IDLE;
        prefs.edit().remove("dl_id").remove("dl_entry").apply();
        if (e != null && urlIndex + 1 < e.urls.size()) {
            setStatus("Source " + (urlIndex + 1) + " failed (" + why + "). Trying next source...");
            startDownload(e, urlIndex + 1);
            return;
        }
        hideProgress();
        setStatus("Download failed: " + why);
        renderList();
    }

    private void onDownloaded() {
        final UpdateEntry e = active;
        final File f = new File(targetDir(), e.filename);
        if (!f.exists()) {
            downloadFailed("downloaded file is missing");
            return;
        }
        phase = Phase.VERIFYING;
        prefs.edit().remove("dl_id").remove("dl_entry").apply();
        setStatus("Verifying " + e.filename + "...");
        setProgress(0, "Verifying SHA-256: 0%");
        renderList();
        io.execute(() -> {
            try {
                final long len = f.length();
                final String actual = FileOps.sha256(f,
                        pct -> ui.post(() -> setProgress(pct, "Verifying SHA-256: " + pct + "%")));
                final boolean sizeOk = e.size <= 0 || len == e.size;
                final boolean hashKnown = !e.sha256.isEmpty();
                final boolean hashOk = hashKnown && actual.equalsIgnoreCase(e.sha256);
                ui.post(() -> {
                    hideProgress();
                    if (!sizeOk || (hashKnown && !hashOk)) {
                        f.delete();
                        phase = Phase.IDLE;
                        setStatus("VERIFICATION FAILED - file deleted.\n"
                                + (sizeOk ? "" : "Size " + len + " != expected " + e.size + ".\n")
                                + (hashKnown && !hashOk ? "SHA-256 " + actual + "\nexpected " + e.sha256 : ""));
                    } else {
                        phase = Phase.READY;
                        readyFile = f;
                        prefs.edit().putString("ready_name", e.filename).apply();
                        setStatus(hashOk
                                ? "Downloaded and SHA-256 verified: " + e.filename
                                : "Downloaded, but the manifest has no SHA-256, so it is UNVERIFIED.\n"
                                  + "Computed SHA-256: " + actual);
                    }
                    renderList();
                });
            } catch (final Exception ex) {
                ui.post(() -> {
                    hideProgress();
                    phase = Phase.IDLE;
                    setStatus("Verification error: " + ex);
                    renderList();
                });
            }
        });
    }

    // ---------------------------------------------------------------- export

    private void exportReady() {
        final File f = readyFile;
        if (f == null || !f.exists() || busy()) {
            return;
        }
        phase = Phase.EXPORTING;
        setStatus("Copying to Downloads/ProjectZest ...");
        setProgress(0, "Copying: 0%");
        renderList();
        io.execute(() -> {
            try {
                final String where = FileOps.exportToDownloads(getContentResolver(), f,
                        pct -> ui.post(() -> setProgress(pct, "Copying: " + pct + "%")));
                ui.post(() -> {
                    hideProgress();
                    phase = Phase.READY;
                    setStatus("Copied to " + where + " (the name may differ if a file already existed).");
                    renderList();
                });
            } catch (final Exception ex) {
                ui.post(() -> {
                    hideProgress();
                    phase = Phase.READY;
                    setStatus("Copy failed: " + ex);
                    renderList();
                });
            }
        });
    }

    // ---------------------------------------------------------------- state

    private void restoreState() {
        String entryJson = prefs.getString("dl_entry", null);
        long id = prefs.getLong("dl_id", -1);
        if (entryJson != null && id != -1) {
            try {
                active = UpdateEntry.fromJson(new JSONObject(entryJson));
                dlId = id;
                urlIndex = prefs.getInt("dl_idx", 0);
                phase = Phase.DOWNLOADING;
                setStatus("Resuming tracking of " + active.filename);
                setProgress(-1, "...");
                ui.post(pollTask);
                return;
            } catch (Exception ignored) {
                prefs.edit().remove("dl_id").remove("dl_entry").apply();
            }
        }
        String ready = prefs.getString("ready_name", null);
        File dir = targetDir();
        if (ready != null && dir != null) {
            File f = new File(dir, ready);
            if (f.exists()) {
                readyFile = f;
                phase = Phase.READY;
                setStatus("Previously downloaded: " + ready);
            } else {
                prefs.edit().remove("ready_name").apply();
            }
        }
    }
}
