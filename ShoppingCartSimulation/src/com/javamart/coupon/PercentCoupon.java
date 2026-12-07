package com.javamart.coupon;

import com.javamart.model.Cart;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PercentCoupon extends Coupon {
    private final int percent;

    public PercentCoupon(String code, int percent, String minOrder) {
        super(code, minOrder);
        this.percent = percent;
    }

    @Override
    public BigDecimal discount(Cart cart) {
        return cart.subtotal().multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() { return percent + "% off orders over $" + minOrder; }
}
