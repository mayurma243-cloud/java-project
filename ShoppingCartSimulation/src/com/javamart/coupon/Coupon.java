package com.javamart.coupon;

import com.javamart.model.Cart;

import java.math.BigDecimal;

/** Base class for all discount coupons. */
public abstract class Coupon {
    protected final String code;
    protected final BigDecimal minOrder;

    protected Coupon(String code, String minOrder) {
        this.code = code;
        this.minOrder = new BigDecimal(minOrder);
    }

    public String getCode() { return code; }

    public boolean isEligible(Cart cart) {
        return cart.subtotal().compareTo(minOrder) >= 0;
    }

    public abstract BigDecimal discount(Cart cart);
    public abstract String describe();
}
