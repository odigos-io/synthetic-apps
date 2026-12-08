package com.tidewater.shop.orders;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.tidewater.shop.Knobs;

@Service
public class OrderService {
    private final long work = Knobs.millisEnv("ORDER_SERVICE_MS", 3);
    private final AtomicLong sequence = new AtomicLong();
    private final InventoryService inventory;
    private final PaymentService payments;

    public OrderService(InventoryService inventory, PaymentService payments) {
        this.inventory = inventory;
        this.payments = payments;
    }

    public Map<String, Object> placeOrder(int cart) {
        long order = sequence.incrementAndGet();
        long x = inventory.reserve(order) ^ payments.authorize(order) | 1;
        for (long end = System.nanoTime() + work; System.nanoTime() < end;) {
            for (int i = 0; i < 2_000; i++) {
                x ^= x << 13;
                x ^= x >>> 7;
                x ^= x << 17;
            }
        }
        return Map.of("order", "ORD-" + order, "cart", cart, "confirmation", Long.toHexString(x));
    }
}
