package com.tidewater.shop.quote;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

/** Carrier rate estimate for the cart. */
@Component
public class ShippingEstimator {
    private final long work = Knobs.millisEnv("SHIPPING_ESTIMATE_MS", 22);

    public long estimate(long seed) {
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
