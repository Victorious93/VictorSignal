package com.victorious.victorsignal;

public final class RadioProfileTest {
    private static void expect(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
    }
    public static void main(String[] args) {
        expect("Unknown", RadioProfile.family(null, " "));
        expect("Qualcomm", RadioProfile.family(" Qualcomm Technologies, Inc.", "qcom"));
        expect("MediaTek", RadioProfile.family("MEDIATEK", "mt6895"));
        expect("Unknown (conflicting hints)", RadioProfile.family("MediaTek", "qcom"));
        expect("Unknown (conflicting hints)", RadioProfile.family("Qualcomm", "mt6789"));
        expect("Possible Qualcomm (hardware hint)", RadioProfile.family(null, "MSM8998"));
        expect("Possible MediaTek (hardware hint)", RadioProfile.family("unknown", "MT6877V"));
        expect("Other or unknown", RadioProfile.family("Google", "qcom"));
        expect("Unknown", RadioProfile.family(null, "mt"));
        expect("Root service", RadioProfile.identity(0));
        expect("Shell service", RadioProfile.identity(2000));
        expect("Service identity unknown", RadioProfile.identity(-1));
    }
}
