package com.fooddelivery.service;

import com.fooddelivery.domain.Order;
import com.fooddelivery.strategy.PricingStrategy;
import com.fooddelivery.strategy.PromotionalPricingStrategy;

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
    public double calculateFinalTotal(Order order, double distanceInKm, boolean promotionEnabled, double promotionPercent)
    {
        if (order == null)
        {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (!Double.isFinite(distanceInKm) || distanceInKm < 0.0) {
            throw new IllegalArgumentException("Distance must be finite and non-negative");
        }
        if (!Double.isFinite(promotionPercent) || promotionPercent < 0.0 || promotionPercent > 100.0) {
            throw new IllegalArgumentException("Promotion percent must be between 0 and 100");
        }
        double deliveryFee =
                pricingStrategy.calculateDeliveryFee(distanceInKm);

        double discount = 0.0;

        if (promotionEnabled) {
            PromotionalPricingStrategy promotionalStrategy =
                    new PromotionalPricingStrategy(promotionPercent / 100.0);

            discount = promotionalStrategy.calculateDiscount(order.getTotal());
        }

        order.setDeliveryFee(deliveryFee);
        order.setDiscount(discount);

        return order.getFinalTotal();
    }
}