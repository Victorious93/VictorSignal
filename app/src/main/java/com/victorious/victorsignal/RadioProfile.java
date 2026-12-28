package com.victorious.victorsignal;

import java.util.Locale;

/** Read-only build hints. Never use them to authorize a radio operation. */
final class RadioProfile {
    static String clean(String value) {
        if (value == null || value.trim().isEmpty() || "unknown".equalsIgnoreCase(value.trim()))
            return "Unknown";
        return value.trim();
    }

    static String family(String manufacturer, String hardware) {
        String vendor = clean(manufacturer).toLowerCase(Locale.ROOT);
        String board = clean(hardware).toLowerCase(Locale.ROOT);
        boolean q = vendor.matches("(qualcomm|qcom)\\b.*");
        boolean m = vendor.matches("(mediatek|mtk)\\b.*");
        boolean qBoard = board.equals("qcom") || board.matches("msm[0-9]{4}.*");
        boolean mBoard = board.equals("mtk") || board.matches("mt[0-9]{4}.*");
        if ((q && mBoard) || (m && qBoard)) return "Unknown (conflicting hints)";
        if (q || m) return q ? "Qualcomm" : "MediaTek";
        if (!vendor.equals("unknown")) return "Other or unknown";
        if (qBoard) return "Possible Qualcomm (hardware hint)";
        if (mBoard) return "Possible MediaTek (hardware hint)";
        return "Unknown";
    }

    static String identity(int uid) {
        if (uid == 0) return "Root service";
        if (uid == 2000) return "Shell service";
        return "Service identity unknown";
    }
}
