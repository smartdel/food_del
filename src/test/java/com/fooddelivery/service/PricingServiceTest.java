package com.fooddelivery.service;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.strategy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PricingServiceTest {

    private Order testOrder;

    @BeforeEach
    void setUp() {
        Address address = new Address("Main St", "Ramallah", "Downtown");
        Customer customer = new Customer(1L, "Tala", "tala@test.com", "pass123", address);
        Restaurant restaurant = new Restaurant(1L, "Burger House", true, "Downtown", 10.0, 31.9, 35.2);
        testOrder = new Order(101L, customer, restaurant);
    }

    @Test
    @DisplayName("US4.2 & US4.3 - Normal Pricing Strategy calculates fee by distance")
    void testNormalPricing() {
        PricingService service = new PricingService(new NormalPricingStrategy());

        double fee = service.calculateDeliveryFee(10.0);
        assertEquals(15.0, fee);

        service.calculateFinalTotal(testOrder, 10.0);
        assertEquals(15.0, testOrder.getDeliveryFee());
    }

    @Test
    @DisplayName("US4.3 - Peak Hour Pricing Strategy applies 1.5x surge")
    void testPeakHourPricing() {
        PricingService service = new PricingService(new PeakHourPricingStrategy());

        double fee = service.calculateDeliveryFee(10.0);
        assertEquals(22.5, fee);
    }

    @Test
    @DisplayName("US4.3 - Express Delivery Pricing adds surcharge")
    void testExpressDeliveryPricing() {
        PricingService service = new PricingService(new ExpressDeliveryPricingStrategy());

        double fee = service.calculateDeliveryFee(10.0);
        assertEquals(20.0, fee);
    }

    @Test
    @DisplayName("US4.3 - Promotional Pricing applies discount")
    void testPromotionalPricing() {
        PricingService service = new PricingService(new PromotionalPricingStrategy(0.20));

        double fee = service.calculateDeliveryFee(10.0);
        assertEquals(15.0, fee);

        PromotionalPricingStrategy promo = (PromotionalPricingStrategy) service.getPricingStrategy();
        double discount = promo.calculateDiscount(100.0);
        assertEquals(20.0, discount);
    }

    @Test
    @DisplayName("US4.2 - Negative distance should throw exception")
    void testNegativeDistanceThrowsException() {
        PricingService service = new PricingService(new NormalPricingStrategy());

        assertThrows(IllegalArgumentException.class, () -> {
            service.calculateDeliveryFee(-5.0);
        });
    }
}