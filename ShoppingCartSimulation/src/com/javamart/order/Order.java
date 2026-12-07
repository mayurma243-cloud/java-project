package com.javamart.order;

import com.javamart.model.Cart;
import com.javamart.model.CartItem;
import com.javamart.pricing.PriceBreakdown;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private static int nextId = 1001;

    private final int orderId;
    private final List<String> lines = new ArrayList<>();
    private final PriceBreakdown price;
    private final String payment;
    private final LocalDateTime placedAt = LocalDateTime.now();

    public Order(Cart cart, PriceBreakdown price, String payment) {
        this.orderId = nextId++;
        for (CartItem i : cart.getItems()) {
            lines.add(String.format("%-24s x%-3d $%10s",
                    i.getProduct().getName(), i.getQuantity(), i.lineTotal()));
        }
        this.price = price;
        this.payment = payment;
    }

    public int getOrderId() { return orderId; }
    public List<String> getLines() { return lines; }
    public PriceBreakdown getPrice() { return price; }
    public String getPayment() { return payment; }
    public LocalDateTime getPlacedAt() { return placedAt; }
}
