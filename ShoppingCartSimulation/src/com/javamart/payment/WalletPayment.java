package com.javamart.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class WalletPayment implements PaymentMethod {
    private BigDecimal balance;

    public WalletPayment(String balance) { this.balance = new BigDecimal(balance); }

    @Override
    public boolean pay(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) return false;
        balance = balance.subtract(amount);
        return true;
    }

    @Override
    public String name() {
        return "Wallet (remaining $" + balance.setScale(2, RoundingMode.HALF_UP) + ")";
    }
}
