package com.fooddelivery.service;

import com.fooddelivery.domain.Payment;
import com.fooddelivery.domain.PaymentStatus;

public class PaymentService {
    private static long idCounter = 1L;
    public Payment processPayment(Long orderId, double amount, String paymentMethod)
    {
        if (orderId == null || orderId <= 0)
        {
            throw new IllegalArgumentException("Invalid order ID");
        }
        if (amount <= 0)
        {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
        if (paymentMethod == null || paymentMethod.trim().isEmpty())
        {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
        if (!paymentMethod.trim().equalsIgnoreCase("CASH"))
        {
            Payment failedPayment = new Payment(idCounter++, orderId, amount, paymentMethod);
            failedPayment.setStatus(PaymentStatus.FAILED);
            throw new IllegalArgumentException("Only CASH payment method is supported");
        }

        Payment payment = new Payment(idCounter++, orderId, amount, "CASH");
        payment.setStatus(PaymentStatus.PAID);
        return payment;
    }

    public boolean processExistingPayment(Payment payment)
    {
        if (payment == null)
        {
            throw new IllegalArgumentException("Payment cannot be null");
        }

        if (payment.getAmount() <= 0 || payment.getPaymentMethod() == null
                || !payment.getPaymentMethod().trim().equalsIgnoreCase("CASH"))
        {
            payment.setStatus(PaymentStatus.FAILED);
            return false;
        }

        payment.setStatus(PaymentStatus.PAID);
        return true;
    }
}