package com.tidewater.shop.search;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

/**
 * The source of the search tail. Every call reads an index segment; one call
 * in COLD_SEGMENT_EVERY finds it cold and decodes it in full. The slow calls
 * come on a fixed rotation, not at random, so every window has the same share.
 */
@Component
public class SegmentReader {
    private final long warm = Knobs.millisEnv("SEGMENT_WARM_MS", 6);
    private final long cold = Knobs.millisEnv("SEGMENT_COLD_MS", 700);
    private final int coldEvery = Knobs.intEnv("COLD_SEGMENT_EVERY", 12);
    private final AtomicLong calls = new AtomicLong();

    public long readSegment(long terms) {
        long work = calls.incrementAndGet() % coldEvery == 0 ? cold : warm;
        long x = terms | 1;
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
