package com.tidewater.shop.quote;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Latency breakdown case: a steady, slow request whose time is three frames down. */
@RestController
public class QuoteController {
    private final QuoteService quotes;

    public QuoteController(QuoteService quotes) {
        this.quotes = quotes;
    }

    @GetMapping("/checkout/quote")
    public Map<String, Object> quote(@RequestParam(defaultValue = "1") int cart) {
        return quotes.buildQuote(cart);
    }
}
