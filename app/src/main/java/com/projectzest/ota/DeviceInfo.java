/*
 * Copyright (C) 2026 ProjectZest
 * SPDX-License-Identifier: Apache-2.0
 */
package com.projectzest.ota;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/** Reads ROM/device system properties through the public "getprop" tool (no hidden APIs). */
final class DeviceInfo {
    final String unicaDevice;      // ro.unica.device
    final String unicaVersion;     // ro.unica.version
    final long unicaTimestamp;     // ro.unica.timestamp
    final String unicaFingerprint; // ro.unica.fingerprint
    final String productDevice;    // ro.product.device   (display only)
    final String productModel;     // ro.product.model    (display only)
    final String securityPatch;    // ro.build.version.security_patch (display only)

    private DeviceInfo() {
        unicaDevice = getprop("ro.unica.device");
        unicaVersion = getprop("ro.unica.version");
        unicaTimestamp = parseLong(getprop("ro.unica.timestamp"));
        unicaFingerprint = getprop("ro.unica.fingerprint");
        productDevice = getprop("ro.product.device");
        productModel = getprop("ro.product.model");
        securityPatch = getprop("ro.build.version.security_patch");
    }

    static DeviceInfo read() {
        return new DeviceInfo();
    }

    boolean romPropsReadable() {
        return !unicaVersion.isEmpty();
    }

    private static long parseLong(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return 0L;
        }
    }

    static String getprop(String key) {
        try {
            Process p = new ProcessBuilder("/system/bin/getprop", key)
                    .redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line = r.readLine();
                p.waitFor();
                return line == null ? "" : line.trim();
            }
        } catch (Exception e) {
            return "";
        }
    }

    String describe() {
        return "ROM device (ro.unica.device): " + orUnknown(unicaDevice)
                + "\nROM version (ro.unica.version): " + orUnknown(unicaVersion)
                + "\nROM timestamp (ro.unica.timestamp): " + (unicaTimestamp == 0 ? "unknown" : String.valueOf(unicaTimestamp))
                + "\nProduct device / model: " + orUnknown(productDevice) + " / " + orUnknown(productModel)
                + "\nSecurity patch: " + orUnknown(securityPatch);
    }

    private static String orUnknown(String s) {
        return s.isEmpty() ? "unknown" : s;
    }
}
