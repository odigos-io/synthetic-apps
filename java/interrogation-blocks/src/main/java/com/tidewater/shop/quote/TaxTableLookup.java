package com.tidewater.shop.quote;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

/** The hotspot of the quote: scans the tax tables for the destination's jurisdiction. */
@Component
public class TaxTableLookup {
    private final long work = Knobs.millisEnv("TAX_LOOKUP_MS", 170);

    public long resolveJurisdiction(long seed) {
        long x = seed | 1;
        for (long end = System.nanoTime() + work; System.nanoTime() < end;) {
            for (int i = 0; i < 2_000; i++) {
                x ^= x << 13;
                x ^= x >>> 7;
                x ^= x << 17;
            }
        }
        return x;
    }
}
