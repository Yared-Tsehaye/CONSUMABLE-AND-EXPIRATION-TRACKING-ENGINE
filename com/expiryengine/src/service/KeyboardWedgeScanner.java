package com.expiryengine.service;

import com.expiryengine.domain.ScannerInput;

/**
 * Member 3 - Sagni: keyboard-wedge scanner (USB scanners type the code).
 * FR-03. Enhancements: trims whitespace/newlines scanners append,
 * accepts "BARCODE|BATCH|EXP" QR payloads by returning the raw string
 * (callers split on '|'), rejects too-short scans with a clear message.
 */
public class KeyboardWedgeScanner implements ScannerInput {

    @Override
    public String readCode(String raw) {
        if (raw == null) throw new IllegalArgumentException("No scan input - rescan");
        String s = raw.replaceAll("[\\r\\n\\t]", "").trim();
        if (s.length() < 4) throw new IllegalArgumentException("Scan too short - rescan or type barcode (>=4)");
        if (s.length() > 128) throw new IllegalArgumentException("Scan too long - rescan");
        return s;
    }

    /** Split a QR payload like "100001|B-AMX-01|2026-08-01" into parts. */
    public static String[] splitPayload(String code) {
        if (code == null) return new String[0];
        return code.split("\\|");
    }
}
