package com.tidewater.shop.orders;

import org.springframework.stereotype.Component;

import com.tidewater.shop.Knobs;

@Component
public class InventoryService {
    private final long work = Knobs.millisEnv("INVENTORY_SERVICE_MS", 3);
    private final StockLedger ledger;

    public InventoryService(StockLedger ledger) {
        this.ledger = ledger;
    }

    public long reserve(long order) {
        long x = ledger.debit(order) | 1;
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
