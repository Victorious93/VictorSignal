package com.victorious.victorsignal;
/** Fail-closed policy for manual Wi-Fi restart. No privilege is granted here. */
final class RecoveryGate {
    static final long COOLDOWN_MS=300_000L;
    static String blocked(boolean callsKnownIdle, boolean wifiEnabled, boolean vpnActive,
                          boolean userConfirmedNoTethering, long now, long last) {
        if(!callsKnownIdle)return "Call state unknown or active. Restart blocked.";
        if(!wifiEnabled)return "Wi-Fi is disabled. Enable it manually first.";
        if(vpnActive)return "Active VPN detected. Restart blocked.";
        if(!userConfirmedNoTethering)return "Confirm no hotspot, tethering or critical connection is in use.";
        if(last>=0&&now>=last&&now-last<COOLDOWN_MS)return "Recovery cooldown is active (five minutes).";
        return null;
    }
}
