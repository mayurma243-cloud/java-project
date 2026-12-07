package com.javamart.order;

import com.javamart.model.Cart;
import com.javamart.model.CartItem;
import com.javamart.payment.PaymentMethod;
import com.javamart.pricing.PriceBreakdown;
import com.javamart.pricing.PricingEngine;

import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final List<Order> history = new ArrayList<>();

    public Order checkout(Cart cart, PaymentMethod method) {
        if (cart.isEmpty()) throw new IllegalStateException("Cart is empty.");

        // Re-validate stock right before purchase
        for (CartItem i : cart.getItems()) {
            if (i.getQuantity() > i.getProduct().getStock())
                throw new IllegalStateException("Stock changed for " + i.getProduct().getName());
        }

        PriceBreakdown price = PricingEngine.calculate(cart);
        if (!method.pay(price.total))
            throw new IllegalStateException("Payment failed via " + method.name() + ".");

        for (CartItem i : cart.getItems()) i.getProduct().reduceStock(i.getQuantity());
        Order order = new Order(cart, price, method.name());
        history.add(order);
        cart.clear();
        return order;
    }

    public List<Order> getHistory() { return history; }
}
