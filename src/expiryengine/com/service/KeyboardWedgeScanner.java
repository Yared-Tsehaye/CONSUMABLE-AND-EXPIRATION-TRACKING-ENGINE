package com.expiryengine.service;

import com.expiryengine.domain.ScannerInput;
public class KeyboardWedgeScanner implements ScannerInput {

    @Override
    public String readCode(String raw) {
        if (raw == null) throw new IllegalArgumentException("No scan input - rescan");
        String s = raw.replaceAll("[\\r\\n\\t]", "").trim();
        if (s.length() < 4) throw new IllegalArgumentException("Scan too short - rescan or type barcode (>=4)");
        if (s.length() > 128) throw new IllegalArgumentException("Scan too long - rescan");
        return s;
    }

    public static String[] splitPayload(String code) {
        if (code == null) return new String[0];
        return code.split("\\|");
    }
}
