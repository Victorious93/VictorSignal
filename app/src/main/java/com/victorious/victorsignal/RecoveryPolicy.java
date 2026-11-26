package com.victorious.victorsignal;

/** Pure state machine: failed HTTPS probes are not proof of radio failure. */
public final class RecoveryPolicy {
    public enum Action { NONE, RETRY, ALERT }
    private int failures;
    private long lastAlert = -1;
    public synchronized Action observe(boolean success, long nowMs, boolean recoveryEnabled) {
        if (success) { failures = 0; return Action.NONE; }
        failures = Math.min(failures + 1, 1000);
        if (!recoveryEnabled) return Action.NONE;
        if (failures >= 3 && (lastAlert < 0 || nowMs - lastAlert >= 300_000)) {
            lastAlert = nowMs; return Action.ALERT;
        }
        return failures < 3 ? Action.RETRY : Action.NONE;
    }
    public synchronized void reset() { failures = 0; lastAlert = -1; }
    public static int retrySeconds(int base) { return Math.max(15, Math.min(base, 30)); }
}
