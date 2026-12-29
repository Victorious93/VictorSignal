package com.victorious.victorsignal;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import java.util.List;
import java.util.function.LongSupplier;

final class SimRadioAudit {
    static String inspect(Context context) {
        if (!context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY))
            return "Telephony unavailable.";
        if (context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED)
            return "Grant phone state permission to check active SIMs.";
        SubscriptionManager subscriptions = context.getSystemService(SubscriptionManager.class);
        TelephonyManager phone = context.getSystemService(TelephonyManager.class);
        if (subscriptions == null || phone == null) return "Phone service unavailable.";
        List<SubscriptionInfo> active;
        try {
            active = subscriptions.getActiveSubscriptionInfoList();
        } catch (SecurityException denied) {
            return "SIM access denied.";
        } catch (RuntimeException unavailable) {
            return "SIM inventory unavailable.";
        }
        if (active == null || active.isEmpty()) return "No visible active SIMs.";
        StringBuilder out = new StringBuilder("Network types · read-only snapshot");
        for (SubscriptionInfo info : active) {
            int slot = info.getSimSlotIndex();
            out.append("\n\n").append(slot < 0 ? "Unknown SIM slot" : "SIM " + (slot + 1));
            try {
                TelephonyManager sim = phone.createForSubscriptionId(info.getSubscriptionId());
                if (sim == null) {
                    out.append("\nPhone service unavailable");
                    continue;
                }
                try {
                    out.append("\nData radio · ").append(NetworkInspector.radio(sim.getDataNetworkType()));
                } catch (RuntimeException ignored) {
                    out.append("Unavailable");
                }
                if (Build.VERSION.SDK_INT >= 33) {
                    appendPolicies(context, sim, out);
                } else {
                    out.append("\nPolicy reads require Android 13 or later.");
                }
            } catch (RuntimeException unavailable) {
                out.append("\nPolicy unavailable");
            }
        }
        return out.append("\n\nEach row describes one source. Individual bands and the combined policy remain unverified.").toString();
    }

    @android.annotation.TargetApi(33)
    private static void appendPolicies(Context context, TelephonyManager sim, StringBuilder out) {
        if (!sim.hasCarrierPrivileges() &&
                context.checkSelfPermission("android.permission.READ_PRIVILEGED_PHONE_STATE")
                        != PackageManager.PERMISSION_GRANTED) {
            out.append("\nPolicy hidden · requires carrier or privileged phone access.");
            return;
        }
        out.append("\nModem support · ").append(types(sim::getSupportedRadioAccessFamily));
        out.append("\nUser policy · ").append(types(() -> allowed(context, sim,
                TelephonyManager.ALLOWED_NETWORK_TYPES_REASON_USER)));
        out.append("\nCarrier policy · ").append(types(() -> allowed(context, sim,
                TelephonyManager.ALLOWED_NETWORK_TYPES_REASON_CARRIER)));
    }

    // Lint cannot infer the alternative carrier grant across the supplier boundary.
    @android.annotation.SuppressLint("MissingPermission")
    @android.annotation.TargetApi(33)
    private static long allowed(Context context, TelephonyManager sim, int reason) {
        if (context.checkSelfPermission("android.permission.READ_PRIVILEGED_PHONE_STATE")
                != PackageManager.PERMISSION_GRANTED && !sim.hasCarrierPrivileges()) {
            throw new SecurityException();
        }
        return sim.getAllowedNetworkTypesForReason(reason);
    }

    @android.annotation.TargetApi(33)
    private static String types(LongSupplier read) {
        return RadioPolicyRead.describe(read, TelephonyManager.NETWORK_TYPE_BITMASK_LTE,
                TelephonyManager.NETWORK_TYPE_BITMASK_NR);
    }
}
