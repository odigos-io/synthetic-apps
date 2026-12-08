package com.tidewater.shop.search;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.tidewater.shop.Knobs;

@Service
public class SearchService {
    private final long work = Knobs.millisEnv("SEARCH_SERVICE_MS", 3);
    private final CatalogIndex index;
    private final ResultRanker ranker;

    public SearchService(CatalogIndex index, ResultRanker ranker) {
        this.index = index;
        this.ranker = ranker;
    }

    public Map<String, Object> find(String query) {
        long matches = index.lookup(query.hashCode());
        long x = ranker.rank(matches) | 1;
        for (long end = System.nanoTime() + work; System.nanoTime() < end;) {
            for (int i = 0; i < 2_000; i++) {
                x ^= x << 13;
                x ^= x >>> 7;
                x ^= x << 17;
            }
        }
        return Map.of("query", query, "hits", Math.floorMod(x, 40L));
    }
}
