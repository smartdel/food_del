
        package com.fooddelivery.service;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.strategy.ExpressDeliveryPricingStrategy;
import com.fooddelivery.strategy.NormalPricingStrategy;
import com.fooddelivery.strategy.PeakHourPricingStrategy;
import com.fooddelivery.strategy.PricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private Order testOrder;
    private PricingService service;

    @BeforeEach
    void setUp() {
        Address address =
                new Address("Main St", "Ramallah", "Downtown");

        Customer customer =
                new Customer(1L, "Tala", "tala@test.com", "pass123", address);

        Restaurant restaurant =
                new Restaurant(
                        1L, "Burger House", true,
                        "Downtown", 10.0, 31.9, 35.2
                );

        testOrder = new Order(101L, customer, restaurant);

        testOrder.addOrderItem(
                new OrderItem(
                        new MenuItem(
                                1L, "Burger", "Beef burger", 100.0, true
                        ),
                        1
                )
        );

        service = new PricingService(new NormalPricingStrategy());
    }

    @Test
    @DisplayName("Normal pricing calculates delivery fee and final total")
    void testNormalPricing() {
        assertEquals(15.0, service.calculateDeliveryFee(10.0), 0.001);

        double total = service.calculateFinalTotal(
                testOrder, 10.0, false, 20.0
        );

        assertEquals(15.0, testOrder.getDeliveryFee(), 0.001);
        assertEquals(0.0, testOrder.getDiscount(), 0.001);
        assertEquals(115.0, total, 0.001);
    }

    @Test
    @DisplayName("Peak-hour pricing applies 1.5x surge")
    void testPeakHourPricing() {
        service.setPricingStrategy(new PeakHourPricingStrategy());

        double fee = service.calculateDeliveryFee(10.0);
        double total = service.calculateFinalTotal(
                testOrder, 10.0, false, 20.0
        );

        assertEquals(22.5, fee, 0.001);
        assertEquals(22.5, testOrder.getDeliveryFee(), 0.001);
        assertEquals(122.5, total, 0.001);
    }

    @Test
    @DisplayName("Express delivery pricing adds its surcharge")
    void testExpressDeliveryPricing() {
        service.setPricingStrategy(new ExpressDeliveryPricingStrategy());

        double fee = service.calculateDeliveryFee(10.0);
        double total = service.calculateFinalTotal(
                testOrder, 10.0, false, 20.0
        );

        assertEquals(20.0, fee, 0.001);
        assertEquals(20.0, testOrder.getDeliveryFee(), 0.001);
        assertEquals(120.0, total, 0.001);
    }

    @Test
    @DisplayName("Enabled promotion deducts the specified percentage")
    void testPromotionEnabled() {
        double total = service.calculateFinalTotal(
                testOrder, 10.0, true, 20.0
        );

        assertEquals(15.0, testOrder.getDeliveryFee(), 0.001);
        assertEquals(20.0, testOrder.getDiscount(), 0.001);
        assertEquals(95.0, total, 0.001);
    }

    @Test
    @DisplayName("Disabled promotion does not apply a discount")
    void testPromotionDisabled() {
        double total = service.calculateFinalTotal(
                testOrder, 10.0, false, 20.0
        );

        assertEquals(15.0, testOrder.getDeliveryFee(), 0.001);
        assertEquals(0.0, testOrder.getDiscount(), 0.001);
        assertEquals(115.0, total, 0.001);
    }

    @Test
    @DisplayName("Zero-percent promotion applies no discount")
    void testZeroPercentPromotion() {
        double total = service.calculateFinalTotal(
                testOrder, 10.0, true, 0.0
        );

        assertEquals(0.0, testOrder.getDiscount(), 0.001);
        assertEquals(115.0, total, 0.001);
    }

    @Test
    @DisplayName("100-percent promotion discounts the entire order subtotal")
    void testFullPromotion() {
        double total = service.calculateFinalTotal(
                testOrder, 10.0, true, 100.0
        );

        assertEquals(100.0, testOrder.getDiscount(), 0.001);
        assertEquals(15.0, total, 0.001);
    }

    @Test
    @DisplayName("Negative delivery distance is rejected")
    void testNegativeDistanceThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateDeliveryFee(-5.0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, -5.0, false, 0.0
                )
        );
    }

    @Test
    @DisplayName("NaN delivery distance is rejected")
    void testNaNDistanceThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, Double.NaN, false, 0.0
                )
        );
    }

    @Test
    @DisplayName("Infinite delivery distance is rejected")
    void testInfiniteDistanceThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, Double.POSITIVE_INFINITY, false, 0.0
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, Double.NEGATIVE_INFINITY, false, 0.0
                )
        );
    }

    @Test
    @DisplayName("Negative promotion percentage is rejected")
    void testNegativePromotionThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, 10.0, true, -1.0
                )
        );
    }

    @Test
    @DisplayName("Promotion above 100 percent is rejected")
    void testPromotionAbove100ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, 10.0, true, 100.01
                )
        );
    }

    @Test
    @DisplayName("NaN promotion percentage is rejected")
    void testNaNPromotionThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, 10.0, true, Double.NaN
                )
        );
    }

    @Test
    @DisplayName("Infinite promotion percentage is rejected")
    void testInfinitePromotionThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, 10.0, true, Double.POSITIVE_INFINITY
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        testOrder, 10.0, true, Double.NEGATIVE_INFINITY
                )
        );
    }

    @Test
    @DisplayName("Null order is rejected")
    void testNullOrderThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateFinalTotal(
                        null, 10.0, false, 0.0
                )
        );
    }

    @Test
    @DisplayName("Constructor rejects a null pricing strategy")
    void constructorRejectsNullStrategy() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PricingService(null)
        );
    }

    @Test
    @DisplayName("Setting a null pricing strategy is rejected")
    void setPricingStrategyRejectsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.setPricingStrategy(null)
        );
    }

    @Test
    @DisplayName("Getter returns the current pricing strategy")
    void getPricingStrategyReturnsCurrentStrategy() {
        PricingStrategy strategy = service.getPricingStrategy();

        assertNotNull(strategy);
        assertInstanceOf(NormalPricingStrategy.class, strategy);
    }

    @Test
    @DisplayName("Changing strategy changes the delivery fee")
    void changingStrategyChangesDeliveryFee() {
        assertEquals(15.0, service.calculateDeliveryFee(10.0), 0.001);

        service.setPricingStrategy(new PeakHourPricingStrategy());

        assertInstanceOf(
                PeakHourPricingStrategy.class,
                service.getPricingStrategy()
        );
        assertEquals(22.5, service.calculateDeliveryFee(10.0), 0.001);
    }

    @Test
    @DisplayName("Promotion is calculated from the order subtotal")
    void promotionUsesOrderSubtotal() {
        testOrder.addOrderItem(
                new OrderItem(
                        new MenuItem(
                                2L, "Fries", "French fries", 10.0, true
                        ),
                        1
                )
        );

        double total = service.calculateFinalTotal(
                testOrder, 10.0, true, 10.0
        );

        assertEquals(110.0, testOrder.getTotal(), 0.001);
        assertEquals(11.0, testOrder.getDiscount(), 0.001);
        assertEquals(104.0, total, 0.001);
    }
}
