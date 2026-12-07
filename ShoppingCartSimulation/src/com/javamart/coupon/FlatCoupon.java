package com.javamart.coupon;

import com.javamart.model.Cart;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FlatCoupon extends Coupon {
    private final BigDecimal amount;

    public FlatCoupon(String code, String amount, String minOrder) {
        super(code, minOrder);
        this.amount = new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal discount(Cart cart) { return amount.min(cart.subtotal()); }

    @Override
    public String describe() { return "$" + amount + " off orders over $" + minOrder; }
}
