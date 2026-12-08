package com.tidewater.shop.orders;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

/** A second, rarer source of failed orders: one order in CARD_FAIL_EVERY is declined. */
@Component
public class CardValidator {
    private final long work = Knobs.millisEnv("CARD_VALIDATOR_MS", 4);
    private final int failEvery = Knobs.intEnv("CARD_FAIL_EVERY", 10);

    public long check(long order) {
        long x = order | 1;
        for (long end = System.nanoTime() + work; System.nanoTime() < end;) {
            for (int i = 0; i < 2_000; i++) {
                x ^= x << 13;
                x ^= x >>> 7;
                x ^= x << 17;
            }
        }
        if (order % failEvery == 3) {
            throw new IllegalStateException("card declined by issuer: do not honor");
        }
        return x;
    }
}
