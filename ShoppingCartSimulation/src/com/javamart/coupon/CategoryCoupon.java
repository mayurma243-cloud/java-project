package com.javamart.coupon;

import com.javamart.model.Cart;
import com.javamart.model.CartItem;
import com.javamart.model.Category;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CategoryCoupon extends Coupon {
    private final Category category;
    private final int percent;

    public CategoryCoupon(String code, Category category, int percent) {
        super(code, "0");
        this.category = category;
        this.percent = percent;
    }

    @Override
    public boolean isEligible(Cart cart) {
        for (CartItem i : cart.getItems())
            if (i.getProduct().getCategory() == category) return true;
        return false;
    }

    @Override
    public BigDecimal discount(Cart cart) {
        BigDecimal base = BigDecimal.ZERO;
        for (CartItem i : cart.getItems())
            if (i.getProduct().getCategory() == category) base = base.add(i.lineTotal());
        return base.multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String describe() { return percent + "% off all " + category + " items"; }
}
