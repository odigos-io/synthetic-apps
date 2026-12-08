package com.tidewater.shop.quote;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.tidewater.shop.Knobs;

@Service
public class QuoteService {
    private final long work = Knobs.millisEnv("QUOTE_SERVICE_MS", 16);
    private final PricingEngine pricing;
    private final ShippingEstimator shipping;

    public QuoteService(PricingEngine pricing, ShippingEstimator shipping) {
        this.pricing = pricing;
        this.shipping = shipping;
    }

    public Map<String, Object> buildQuote(int cart) {
        long total = pricing.priceCart(cart);
        long freight = shipping.estimate(cart);
        long x = total ^ freight | 1;
        for (long end = System.nanoTime() + work; System.nanoTime() < end;) {
            for (int i = 0; i < 2_000; i++) {
                x ^= x << 13;
                x ^= x >>> 7;
                x ^= x << 17;
            }
        }
        return Map.of("cart", cart, "totalCents", Math.floorMod(total, 500_000L), "shippingCents", Math.floorMod(freight, 5_000L),
                "checksum", x);
    }
}
