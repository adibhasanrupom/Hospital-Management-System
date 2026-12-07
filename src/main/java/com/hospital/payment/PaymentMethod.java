package com.hospital.payment;

// ABSTRACTION: interface only says what a payment method must do.
// The classes that implement it decide how.
public interface PaymentMethod {

    String getName();

    // returns the total amount after adding the charge of this method
    double calculateTotal(double amount);
}
