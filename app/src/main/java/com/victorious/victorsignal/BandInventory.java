package com.victorious.victorsignal;

import java.util.TreeSet;

/** Device-wide observations only. No identifiers or modem configuration. */
final class BandInventory {
    private final TreeSet<Integer> lte = new TreeSet<>();
    private final TreeSet<Integer> nr = new TreeSet<>();
    private long oldestMs = -1;
    private boolean unknownAge;

    void record(boolean registered, boolean isNr, int[] bands) {
        if (!registered || bands == null) return;
        for (int band : bands) {
            if (band > 0 && band != Integer.MAX_VALUE) {
                (isNr ? nr : lte).add(band);
            }
        }
    }

    void timestamp(long timestamp, long now) {
        if (timestamp <= 0 || timestamp > now) unknownAge = true;
        else oldestMs = Math.max(oldestMs, now - timestamp);
    }

    String age() {
        if (oldestMs < 0) return "Unknown";
        return oldestMs / 1000 + " s" + (unknownAge ? " (some ages unknown)" : "");
    }

    String summary() {
        StringBuilder out = new StringBuilder();
        for (int band : lte) out.append(" B").append(band);
        for (int band : nr) out.append(" n").append(band);
        return out.length() == 0 ? "None reported" : out.toString().trim();
    }
}
