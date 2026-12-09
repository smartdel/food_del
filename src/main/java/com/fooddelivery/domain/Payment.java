package com.fooddelivery.domain;

import com.fooddelivery.service.DateTimeService;
import com.fooddelivery.service.SystemDateTimeService;

import java.time.LocalDateTime;

public class Payment {
    private final Long id;
    private final Long orderId;
    private final double amount;
    private final String paymentMethod;
    private PaymentStatus status;
    private final LocalDateTime timestamp;
    public Payment(Long id, Long orderId, double amount, String paymentMethod) {
        this(id, orderId, amount, paymentMethod, new SystemDateTimeService());
    }
    public Payment(Long id, Long orderId, double amount, String paymentMethod , DateTimeService dateTimeService)
    {
        if (id == null || id <= 0 || orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Payment and order IDs must be positive");
        }
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
        if (dateTimeService == null) {
            throw new IllegalArgumentException("DateTimeService cannot be null");
        }
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod.trim();
        this.status = PaymentStatus.PENDING;
        this.timestamp = dateTimeService.getCurrentDateTime();
    }

    public Long getId()
    { return id; }
    public Long getOrderId()
    { return orderId; }
    public double getAmount()
    { return amount; }
    public String getPaymentMethod()
    { return paymentMethod; }

    public PaymentStatus getStatus()
    { return status; }
    public void setStatus(PaymentStatus status)
    {
        if (status == null) throw new IllegalArgumentException("Payment status cannot be null");
        this.status = status;
    }

    public LocalDateTime getTimestamp()
    { return timestamp; }
}