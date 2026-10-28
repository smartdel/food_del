package com.fooddelivery.service;

import com.fooddelivery.domain.Payment;
import com.fooddelivery.domain.PaymentStatus;

import java.util.concurrent.atomic.AtomicLong;

public class PaymentService {
    private static final AtomicLong ID_COUNTER = new AtomicLong(1L);
    private final DateTimeService dateTimeService;
    public PaymentService() { this(new SystemDateTimeService()); }
    public PaymentService(DateTimeService dateTimeService) {
        if (dateTimeService == null) throw new IllegalArgumentException("DateTimeService cannot be null");
        this.dateTimeService = dateTimeService;
    }
    public Payment processPayment(Long orderId, double amount, String paymentMethod)
    {
        if (orderId == null || orderId <= 0)
        {
            throw new IllegalArgumentException("Invalid order ID");
        }
        if (!Double.isFinite(amount) || amount <= 0)
            throw new IllegalArgumentException("Payment amount must be finite and greater than zero");


        if (paymentMethod == null || paymentMethod.trim().isEmpty())
        {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
        if (!paymentMethod.trim().equalsIgnoreCase("CASH"))
            throw new IllegalArgumentException("Only CASH payment method is supported");

        Payment payment = new Payment(ID_COUNTER.getAndIncrement(), orderId, amount, "CASH", dateTimeService);
        payment.setStatus(PaymentStatus.PAID);
        return payment;
    }

    public boolean processExistingPayment(Payment payment)
    {
        if (payment == null)
        {
            throw new IllegalArgumentException("Payment cannot be null");
        }

        if (!Double.isFinite(payment.getAmount()) || payment.getAmount() <= 0
                || payment.getPaymentMethod() == null
                || !payment.getPaymentMethod().trim().equalsIgnoreCase("CASH")) {
            payment.setStatus(PaymentStatus.FAILED);
            return false;
        }
        payment.setStatus(PaymentStatus.PAID);
        return true;
    }
    }