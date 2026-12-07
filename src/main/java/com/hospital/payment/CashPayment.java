package com.hospital.payment;

public class CashPayment implements PaymentMethod {

    @Override
    public String getName() {
        return "Cash";
    }

    // no extra charge for cash
    @Override
    public double calculateTotal(double amount) {
        return amount;
    }
}
