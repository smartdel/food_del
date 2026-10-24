package com.fooddelivery.service;

import com.fooddelivery.domain.Order;
import com.fooddelivery.strategy.PricingStrategy;

public class PricingService {

    private PricingStrategy pricingStrategy;

    public PricingService(PricingStrategy pricingStrategy)
    {
        if (pricingStrategy == null)
        {
            throw new IllegalArgumentException("Pricing strategy cannot be null");
        }
        this.pricingStrategy = pricingStrategy;
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy)
    {
        if (pricingStrategy == null)
        {
            throw new IllegalArgumentException("Pricing strategy cannot be null");
        }
        this.pricingStrategy = pricingStrategy;
    }

    public PricingStrategy getPricingStrategy()
    {
        return pricingStrategy;
    }
    public double calculateDeliveryFee(double distanceInKm)
    {
        return pricingStrategy.calculateDeliveryFee(distanceInKm);
    }
    public double calculateFinalTotal(Order order, double distanceInKm)
    {
        if (order == null)
        {
            throw new IllegalArgumentException("Order cannot be null");
        }

        double fee = pricingStrategy.calculateDeliveryFee(distanceInKm);
        double discount = pricingStrategy.calculateDiscount(order.getTotal());

        order.setDeliveryFee(fee);
        order.setDiscount(discount);

        return order.getFinalTotal();
    }
}