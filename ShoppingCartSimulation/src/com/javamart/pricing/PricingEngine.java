package com.javamart.pricing;

import com.javamart.coupon.Coupon;
import com.javamart.model.Cart;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PricingEngine {
    public static final BigDecimal TAX_RATE = new BigDecimal("0.08");           // 8%
    public static final BigDecimal FREE_SHIPPING_OVER = new BigDecimal("100.00");
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("7.99");

    private PricingEngine() { }

    public static PriceBreakdown calculate(Cart cart) {
        PriceBreakdown b = new PriceBreakdown();
        b.subtotal = cart.subtotal();
        Coupon c = cart.getCoupon();
        b.discount = (c != null && c.isEligible(cart)) ? c.discount(cart) : BigDecimal.ZERO;
        b.discount = b.discount.setScale(2, RoundingMode.HALF_UP);
        b.afterDiscount = b.subtotal.subtract(b.discount);
        b.tax = b.afterDiscount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        b.shipping = (cart.isEmpty() || b.afterDiscount.compareTo(FREE_SHIPPING_OVER) >= 0)
                ? BigDecimal.ZERO.setScale(2) : SHIPPING_FEE;
        b.total = b.afterDiscount.add(b.tax).add(b.shipping).setScale(2, RoundingMode.HALF_UP);
        return b;
    }
}
