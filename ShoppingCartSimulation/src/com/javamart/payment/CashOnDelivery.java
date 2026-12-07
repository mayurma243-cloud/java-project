package com.javamart.payment;

import java.math.BigDecimal;

public class CashOnDelivery implements PaymentMethod {
    @Override
    public boolean pay(BigDecimal amount) { return true; }

    @Override
    public String name() { return "Cash on Delivery"; }
}
