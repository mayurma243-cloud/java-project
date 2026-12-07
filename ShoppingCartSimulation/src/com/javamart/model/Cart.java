package com.javamart.model;

import com.javamart.coupon.Coupon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cart {
    private final Map<String, CartItem> items = new LinkedHashMap<>();
    private Coupon appliedCoupon;

    public void add(Product p, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        CartItem existing = items.get(p.getId());
        int newQty = (existing == null ? 0 : existing.getQuantity()) + qty;
        if (newQty > p.getStock()) {
            throw new IllegalArgumentException("Only " + p.getStock() + " unit(s) of "
                    + p.getName() + " in stock (cart would have " + newQty + ").");
        }
        if (existing == null) items.put(p.getId(), new CartItem(p, qty));
        else existing.setQuantity(newQty);
    }

    public void updateQuantity(String productId, int qty) {
        String key = productId.trim().toUpperCase();
        CartItem item = items.get(key);
        if (item == null) throw new IllegalArgumentException("Item not in cart.");
        if (qty == 0) { items.remove(key); return; }
        if (qty < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        if (qty > item.getProduct().getStock())
            throw new IllegalArgumentException("Only " + item.getProduct().getStock() + " in stock.");
        item.setQuantity(qty);
    }

    public void remove(String productId) {
        if (items.remove(productId.trim().toUpperCase()) == null)
            throw new IllegalArgumentException("Item not in cart.");
    }

    public void clear() { items.clear(); appliedCoupon = null; }
    public boolean isEmpty() { return items.isEmpty(); }
    public Collection<CartItem> getItems() { return items.values(); }
    public Coupon getCoupon() { return appliedCoupon; }
    public void setCoupon(Coupon c) { appliedCoupon = c; }

    public int totalUnits() {
        int n = 0;
        for (CartItem i : items.values()) n += i.getQuantity();
        return n;
    }

    public BigDecimal subtotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem i : items.values()) sum = sum.add(i.lineTotal());
        return sum.setScale(2, RoundingMode.HALF_UP);
    }
}
