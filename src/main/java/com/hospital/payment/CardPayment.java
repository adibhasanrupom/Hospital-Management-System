package com.hospital.payment;

public class CardPayment implements PaymentMethod {

    @Override
    public String getName() {
        return "Card";
    }

    // 2 percent charge for card
    @Override
    public double calculateTotal(double amount) {
        double total = amount + (amount * 0.02);
        return Math.round(total * 100) / 100.0;
    }
}
