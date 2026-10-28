package com.fooddelivery.service;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.strategy.NormalPricingStrategy;
import com.fooddelivery.strategy.PeakHourPricingStrategy;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantPricingConfigurationTest {
    @Test
    void peakHourIsDeterminedFromConfiguredRestaurantHours() {
        Restaurant restaurant = new Restaurant(1L, "Test Restaurant", true);
        restaurant.configurePeakHourPricing(true, LocalTime.of(12, 0), LocalTime.of(14, 0), 1.75);

        assertTrue(restaurant.isPeakHourNow(LocalTime.of(12, 0)));
        assertTrue(restaurant.isPeakHourNow(LocalTime.of(13, 59)));
        assertFalse(restaurant.isPeakHourNow(LocalTime.of(14, 0)));
        assertEquals(1.75, restaurant.getPeakHourMultiplier());
    }

    @Test
    void peakHourCanBeDisabledAndPromotionCanBeConfigured() {
        Restaurant restaurant = new Restaurant(1L, "Test Restaurant", true);
        restaurant.configurePeakHourPricing(false, LocalTime.of(18, 0), LocalTime.of(21, 0), 1.5);
        restaurant.configurePromotion(true, 25.0);

        assertFalse(restaurant.isPeakHourNow(LocalTime.of(19, 0)));
        assertTrue(restaurant.isPromotionEnabled());
        assertEquals(25.0, restaurant.getPromotionPercent());
        assertThrows(IllegalArgumentException.class, () -> restaurant.configurePromotion(true, 101.0));
    }

    @Test
    void managerPromotionAndSystemPeakPricingAreCombinedInFinalTotal() {
        Restaurant restaurant = new Restaurant(1L, "Test Restaurant", true);
        restaurant.configurePromotion(true, 20.0);
        Customer customer = new Customer(1L, "Test", "test@example.com", "pw",
                new Address("Main St", "Nablus", "Nablus"));
        Order order = new Order(1L, customer, restaurant);
        order.addOrderItem(new com.fooddelivery.domain.OrderItem(
                new MenuItem(1L, "Meal", "Meal", 100.0, true), 1));

        PricingService normal = new PricingService(new NormalPricingStrategy());
        double normalTotal = normal.calculateFinalTotal(order, 10.0, true, 20.0);
        assertEquals(95.0, normalTotal, 0.001);

        PricingService peak = new PricingService(new PeakHourPricingStrategy(1.5));
        double peakTotal = peak.calculateFinalTotal(order, 10.0, true, 20.0);
        assertEquals(102.5, peakTotal, 0.001);
    }
}
