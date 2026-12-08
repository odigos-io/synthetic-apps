package com.tidewater.shop.search;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

@Component
public class CatalogIndex {
    private final long work = Knobs.millisEnv("CATALOG_INDEX_MS", 2);
    private final SegmentReader segments;

    public CatalogIndex(SegmentReader segments) {
        this.segments = segments;
    }

    public long lookup(long terms) {
        long x = segments.readSegment(terms) | 1;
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
