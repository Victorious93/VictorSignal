package com.victorious.victorsignal;

import java.util.function.LongSupplier;

public final class RadioPolicyReadTest {
    static void check(String expected, LongSupplier source) {
        String value = RadioPolicyRead.describe(source, 2L, 8L);
        if (!value.equals(expected)) throw new AssertionError(value);
    }
    public static void main(String[] args) {
        check("Unknown (empty mask)", () -> 0);
        check("LTE listed · NR absent", () -> 2);
        check("LTE absent · NR listed", () -> 8);
        check("LTE listed · NR listed", () -> 11);
        check("LTE absent · NR absent", () -> 4);
        check("Access denied", () -> { throw new SecurityException(); });
        check("Unsupported", () -> { throw new UnsupportedOperationException(); });
        check("Unavailable", () -> { throw new IllegalStateException(); });
    }
}
