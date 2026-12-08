package com.tidewater.shop.orders;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

@Component
public class PaymentService {
    private final long work = Knobs.millisEnv("PAYMENT_SERVICE_MS", 3);
    private final CardValidator cards;

    public PaymentService(CardValidator cards) {
        this.cards = cards;
    }

    public long authorize(long order) {
        long x = cards.check(order) | 1;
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
