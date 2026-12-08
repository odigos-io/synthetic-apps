package com.tidewater.shop.search;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Tail latency case: most requests are fast and about one in twelve is far slower. */
@RestController
public class SearchController {
    private final SearchService search;

    public SearchController(SearchService search) {
        this.search = search;
    }

    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam(defaultValue = "kettle") String q) {
        return search.find(q);
    }
}
