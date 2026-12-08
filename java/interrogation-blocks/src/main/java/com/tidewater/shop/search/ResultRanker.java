package com.tidewater.shop.search;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

/** Orders the matching products. */
@Component
public class ResultRanker {
    private final long work = Knobs.millisEnv("RESULT_RANK_MS", 6);

    public long rank(long seed) {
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
