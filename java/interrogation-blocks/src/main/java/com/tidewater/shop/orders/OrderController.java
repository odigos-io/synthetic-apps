package com.tidewater.shop.orders;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Error breakdown case: a fast request, part of which fails with an exception thrown three frames down. */
@RestController
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping("/orders")
    public Map<String, Object> place(@RequestParam(defaultValue = "1") int cart) {
        return orders.placeOrder(cart);
    }
}
