package com.tidewater.shop.orders;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

/**
 * The main source of failed orders: one order in STOCK_FAIL_EVERY finds its
 * item out of stock. The failures come on a fixed rotation, not at random.
 */
@Component
public class StockLedger {
    private static final String[] SKUS = {"SKU-1042", "SKU-2210", "SKU-3377"};

    private final long work = Knobs.millisEnv("STOCK_LEDGER_MS", 5);
    private final int failEvery = Knobs.intEnv("STOCK_FAIL_EVERY", 4);

    public long debit(long order) {
        long x = order | 1;
        for (long end = System.nanoTime() + work; System.nanoTime() < end;) {
            for (int i = 0; i < 2_000; i++) {
                x ^= x << 13;
                x ^= x >>> 7;
                x ^= x << 17;
            }
        }
        if (order % failEvery == 0) {
            throw new IllegalStateException("insufficient stock for " + SKUS[(int) (order / failEvery % SKUS.length)] + " in warehouse east-2");
        }
        return x;
    }
}
