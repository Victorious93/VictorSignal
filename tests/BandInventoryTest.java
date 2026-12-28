package com.victorious.victorsignal;

public final class BandInventoryTest {
    private static void check(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
    }

    public static void main(String[] args) {
        BandInventory inventory = new BandInventory();
        inventory.record(false, false, new int[]{12});
        inventory.record(true, true, null);
        inventory.record(true, false, new int[]{0, -1, Integer.MAX_VALUE});
        check("None reported", inventory.summary());
        inventory.record(true, false, new int[]{66, 2, 66});
        inventory.record(true, true, new int[]{71, 2});
        check("B2 B66 n2 n71", inventory.summary());
        check("Unknown", inventory.age());
        inventory.timestamp(2000, 7000);
        inventory.timestamp(5000, 7000);
        check("5 s", inventory.age());
        inventory.timestamp(8000, 7000);
        check("5 s (some ages unknown)", inventory.age());
    }
}
