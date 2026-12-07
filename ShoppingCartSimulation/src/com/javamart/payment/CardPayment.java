package com.javamart.payment;

import java.math.BigDecimal;

/** Simulated card payment: only validates the number with the Luhn checksum. */
public class CardPayment implements PaymentMethod {
    private final String cardNumber;

    public CardPayment(String cardNumber) {
        this.cardNumber = cardNumber == null ? "" : cardNumber.replaceAll("\\s", "");
    }

    @Override
    public boolean pay(BigDecimal amount) { return luhnValid(cardNumber); }

    @Override
    public String name() {
        return "Card ending " + cardNumber.substring(Math.max(0, cardNumber.length() - 4));
    }

    static boolean luhnValid(String num) {
        if (!num.matches("\\d{13,19}")) return false;
        int sum = 0;
        boolean dbl = false;
        for (int i = num.length() - 1; i >= 0; i--) {
            int d = num.charAt(i) - '0';
            if (dbl) { d *= 2; if (d > 9) d -= 9; }
            sum += d;
            dbl = !dbl;
        }
        return sum % 10 == 0;
    }
}
