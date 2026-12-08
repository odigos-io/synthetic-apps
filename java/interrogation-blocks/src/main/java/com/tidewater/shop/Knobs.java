package com.tidewater.shop;

/** Environment overrides for the numbers that shape each case. */
public final class Knobs {
    private Knobs() {
    }

    public static int intEnv(String name, int fallback) {
        String v = System.getenv(name);
        return v == null || v.isBlank() ? fallback : Integer.parseInt(v.trim());
    }

    public static long millisEnv(String name, int fallbackMs) {
        return intEnv(name, fallbackMs) * 1_000_000L;
    }
}
