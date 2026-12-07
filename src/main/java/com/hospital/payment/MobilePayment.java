package com.hospital.payment;

public class MobilePayment implements PaymentMethod {

    @Override
    public String getName() {
        return "Mobile Banking";
    }

    // 1.5 percent charge for mobile banking
    @Override
    public double calculateTotal(double amount) {
        double total = amount + (amount * 0.015);
        return Math.round(total * 100) / 100.0;
    }
}
