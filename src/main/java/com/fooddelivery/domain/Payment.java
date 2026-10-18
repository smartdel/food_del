package com.fooddelivery.domain;

import java.time.LocalDateTime;

public class Payment {
    private Long id;
    private Long orderId;
    private double amount;
    private String paymentMethod;
    private PaymentStatus status;
    private LocalDateTime timestamp;

    public Payment(Long id, Long orderId, double amount, String paymentMethod)
    {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = PaymentStatus.PENDING;
        this.timestamp = LocalDateTime.now();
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
    { this.status = status; }

    public LocalDateTime getTimestamp()
    { return timestamp; }
}