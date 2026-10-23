package com.fooddelivery.domain;

import com.fooddelivery.service.DateTimeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTypesTest {


    private static class TestDateTimeService implements DateTimeService
    {
        private LocalDateTime currentDateTime;

        public void setCurrentDateTime(LocalDateTime dateTime)
        {
            this.currentDateTime = dateTime;
        }

        @Override
        public LocalDateTime getCurrentDateTime()
        {
            return currentDateTime;
        }
    }

    private TestDateTimeService dateTimeService;
    private Customer customer;
    private Restaurant restaurant;
    private LocalDateTime fixedNow;

    @BeforeEach
    void setUp() {
        dateTimeService = new TestDateTimeService();
        fixedNow = LocalDateTime.of(2026, 5, 1, 12, 0, 0);
        dateTimeService.setCurrentDateTime(fixedNow);

        customer = new Customer(1L, "Alice", "alice@example.com", "1234567890",
                new Address("Street 1", "City", "Zone A"));
        restaurant = new Restaurant(1L, "Pizza Palace", true);
    }

    @Test
    @DisplayName("US5.1 & US5.2: StandardOrder should have 0 type-specific fee and follow normal rules")
    void testStandardOrderRules() {
        StandardOrder order = new StandardOrder(101L, customer, restaurant);

        assertEquals(0.0, order.getTypeSpecificFee());
        assertDoesNotThrow(() -> order.validateTypeSpecificRules(dateTimeService));
    }

    @Test
    @DisplayName("US5.1 & US5.2: ExpressOrder should add additional delivery fee to total")
    void testExpressOrderAdditionalFee() {
        ExpressOrder order = new ExpressOrder(102L, customer, restaurant);
        order.setDeliveryFee(4.0);

        assertEquals(5.0, order.getTypeSpecificFee());
        assertEquals(9.0, order.getFinalTotal());
    }

    @Test
    @DisplayName("US5.2: ScheduledOrder requires a future delivery time")
    void testScheduledOrderWithFutureTime() {
        LocalDateTime futureTime = fixedNow.plusHours(2);
        ScheduledOrder scheduledOrder = new ScheduledOrder(103L, customer, restaurant, futureTime);

        assertDoesNotThrow(() -> scheduledOrder.validateTypeSpecificRules(dateTimeService));
    }

    @Test
    @DisplayName("US5.2: ScheduledOrder rejects past delivery time")
    void testScheduledOrderRejectsPastTime() {
        LocalDateTime pastTime = fixedNow.minusMinutes(10);
        ScheduledOrder scheduledOrder = new ScheduledOrder(104L, customer, restaurant, pastTime);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> scheduledOrder.validateTypeSpecificRules(dateTimeService));
        assertEquals("Scheduled delivery time must be in the future", exception.getMessage());
    }

    @Test
    @DisplayName("US5.2: ScheduledOrder rejects null delivery time")
    void testScheduledOrderRejectsNullTime() {
        ScheduledOrder scheduledOrder = new ScheduledOrder(105L, customer, restaurant, null);

        assertThrows(IllegalArgumentException.class,
                () -> scheduledOrder.validateTypeSpecificRules(dateTimeService));
    }
}