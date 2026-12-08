package com.tidewater.shop.quote;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

@Component
public class PricingEngine {
    private final long work = Knobs.millisEnv("PRICING_ENGINE_MS", 24);
    private final TaxTableLookup taxTables;

    public PricingEngine(TaxTableLookup taxTables) {
        this.taxTables = taxTables;
    }

    public long priceCart(long items) {
        long x = taxTables.resolveJurisdiction(items) | 1;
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
