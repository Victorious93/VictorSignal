package com.victorious.victorsignal;

import java.util.function.LongSupplier;

/** Render a single Android network-type read without inferring band selection. */
final class RadioPolicyRead {
    static String describe(LongSupplier read, long lte, long nr) {
        try {
            long mask = read.getAsLong();
            if (mask == 0) return "Unknown (empty mask)";
            return "LTE " + presence(mask, lte) + " · NR " + presence(mask, nr);
        } catch (SecurityException denied) {
            return "Access denied";
        } catch (UnsupportedOperationException unsupported) {
            return "Unsupported";
        } catch (RuntimeException unavailable) {
            return "Unavailable";
        }
    }

    private static String presence(long mask, long flag) {
        return (mask & flag) != 0 ? "listed" : "absent";
    }
}
