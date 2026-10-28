package com.fooddelivery.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PromotionalPricingStrategyTest {

    @Test
    void defaultDiscountIsTwentyPercent() {
        assertEquals(20.0, new PromotionalPricingStrategy().calculateDiscount(100.0), 0.001);
    }

    @Test
    void customDiscountRateIsApplied() {
        assertEquals(25.0, new PromotionalPricingStrategy(0.25).calculateDiscount(100.0), 0.001);
    }

    @Test
    void acceptsBoundaryDiscountRates() {
        assertDoesNotThrow(() -> new PromotionalPricingStrategy(0.0));
        assertDoesNotThrow(() -> new PromotionalPricingStrategy(1.0));
    }

    @Test
    void rejectsInvalidDiscountRates() {
        assertThrows(IllegalArgumentException.class, () -> new PromotionalPricingStrategy(-0.1));
        assertThrows(IllegalArgumentException.class, () -> new PromotionalPricingStrategy(1.1));
        assertThrows(IllegalArgumentException.class, () -> new PromotionalPricingStrategy(Double.NaN));
    }

    @Test
    void deliveryFeeIsRatePerKilometre() {
        assertEquals(15.0, new PromotionalPricingStrategy().calculateDeliveryFee(10.0), 0.001);
        assertEquals(0.0, new PromotionalPricingStrategy().calculateDeliveryFee(0.0), 0.001);
    }

    @Test
    void deliveryFeeRejectsInvalidDistance() {
        PromotionalPricingStrategy strategy = new PromotionalPricingStrategy();
        assertThrows(IllegalArgumentException.class, () -> strategy.calculateDeliveryFee(-1.0));
        assertThrows(IllegalArgumentException.class, () -> strategy.calculateDeliveryFee(Double.NaN));
    }

    @Test
    void noDiscountForNonPositiveOrInvalidSubtotal() {
        PromotionalPricingStrategy strategy = new PromotionalPricingStrategy();
        assertEquals(0.0, strategy.calculateDiscount(0.0), 0.001);
        assertEquals(0.0, strategy.calculateDiscount(-5.0), 0.001);
        assertEquals(0.0, strategy.calculateDiscount(Double.NaN), 0.001);
    }
}