
package com.fooddelivery.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Customer customer;
    private Restaurant restaurant;
    private MenuItem burger;
    private Order order;
    private Address address;

    @BeforeEach
    void setUp() {
        address = new Address("Main Street", "Nablus", "Palestine");

        customer = new Customer(
                1L,
                "Farah",
                "farah@example.com",
                "password",
                address
        );

        restaurant = new Restaurant(1L, "Food House", true);

        burger = new MenuItem(
                1L,
                "Burger",
                "Beef burger",
                5.0,
                true
        );
        restaurant.setDeliveryZone("Palestine");
        restaurant.setMinimumOrderValue(10.0);
        restaurant.addMenuItem(burger);

        order = new Order(1L, customer, restaurant);
    }
    @Test
    @DisplayName("US2.3 - Reject orders when restaurant is closed")
    void placeOrderRejectsClosedRestaurant()
    {
        restaurant.setOpen(false);

        order.addOrderItem(new OrderItem(burger, 2));

        assertThrows(
                IllegalArgumentException.class,
                () -> order.placeOrder()
        );
    }
    @Test
    void getIdReturnsCorrectId() {
        assertEquals(1L, order.getid());
    }

    @Test
    void getCustomerReturnsCorrectCustomer() {
        assertSame(customer, order.getCustomer());
    }

    @Test
    void getRestaurantReturnsCorrectRestaurant() {
        assertSame(restaurant, order.getRestaurant());
    }

    @Test
    void newOrderStartsAsPending() {
        assertEquals(OrderStatus.PENDING, order.getOrderStatus());
    }

    @Test
    void getOrderItemsReturnsEmptyListInitially() {
        assertNotNull(order.getOrderitems());
        assertTrue(order.getOrderitems().isEmpty());
    }

    @Test
    void addOrderItemAddsItemToOrder() {
        OrderItem item = new OrderItem(burger, 2);

        order.addOrderItem(item);

        assertEquals(1, order.getOrderitems().size());
        assertSame(item, order.getOrderitems().get(0));
    }

    @Test
    void getTotalCalculatesSumOfItemSubtotals() {
        MenuItem pizza = new MenuItem(
                2L, "Pizza", "Cheese pizza", 8.0, true
        );

        order.addOrderItem(new OrderItem(burger, 2));
        order.addOrderItem(new OrderItem(pizza, 1));

        assertEquals(18.0, order.getTotal(), 0.001);
    }

    @Test
    void placeOrderRejectsEmptyOrder() {
        assertThrows(
                IllegalArgumentException.class,
                () -> order.placeOrder()
        );
    }

    @Test
    void placeOrderAcceptsValidOrder() {
        order.addOrderItem(new OrderItem(burger, 2));

        assertDoesNotThrow(() -> order.placeOrder());
    }

    @Test
    void placeOrderRejectsUnavailableItem() {
        MenuItem unavailablePizza = new MenuItem(
                3L, "Pizza", "Unavailable pizza", 8.0, false
        );

        restaurant.addMenuItem(unavailablePizza);
        order.addOrderItem(new OrderItem(unavailablePizza, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> order.placeOrder()
        );
    }

    @Test
    void placeOrderRejectsItemFromAnotherRestaurant() {
        Restaurant anotherRestaurant =
                new Restaurant(2L, "Other Restaurant", true);

        MenuItem pasta = new MenuItem(
                4L, "Pasta", "Creamy pasta", 7.0, true
        );

        anotherRestaurant.addMenuItem(pasta);
        order.addOrderItem(new OrderItem(pasta, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> order.placeOrder()
        );
    }

    @Test
    void cancelOrderChangesPendingOrderToCancelled() {
        order.cancelOrder();

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
    }



    @Test
    void orderConstructorRejectsNullCustomer() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(2L, null, restaurant)
        );
    }

    @Test
    void orderConstructorRejectsNullRestaurant() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(2L, customer, null)
        );
    }

    @Test
    void orderItemRejectsZeroQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(burger, 0)
        );
    }

    @Test
    void orderItemRejectsNegativeQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(burger, -1)
        );
    }
    @Test
    void addOrderItemRejectsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> order.addOrderItem(null)
        );
    }

    @Test
    void placeOrderRejectsRestaurantOutsideDeliveryZone() {
        restaurant.setDeliveryZone("Nablus");
        order.addOrderItem(new OrderItem(burger, 2));

        assertThrows(IllegalArgumentException.class, () -> order.placeOrder());
    }

    @Test
    void placeOrderRejectsTotalBelowMinimum() {
        order.addOrderItem(new OrderItem(burger, 1));

        assertThrows(IllegalArgumentException.class, () -> order.placeOrder());
    }


    @Test
    void placeOrderRejectsInvalidDeliveryAddress() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Address("", "Nablus", "Palestine")
        );
    }


    @Test
    void placeOrderRecordsOrderInCustomerHistory() {
        order.addOrderItem(new OrderItem(burger, 2));

        order.placeOrder();

        assertTrue(customer.getOrders().contains(order));
    }

    @Test
    void placeOrderKeepsStatusPending() {
        order.addOrderItem(new OrderItem(burger, 2));

        order.placeOrder();

        assertEquals(OrderStatus.PENDING, order.getOrderStatus());
    }
    @Test
    void cancelOrderRejectsAlreadyCancelledOrder() {
        order.cancelOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.cancelOrder()
        );
    }


    @Test
    @DisplayName("US4.1 - Delivered order cannot be modified")
    void testDeliveredOrderCannotBeModified() {
        order.updateStatus(OrderStatus.CONFIRMED);
        order.updateStatus(OrderStatus.PREPARING);
        order.updateStatus(OrderStatus.READY);
        order.updateStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.updateStatus(OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getOrderStatus());

        assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.CANCELLED));

        assertEquals(OrderStatus.DELIVERED, order.getOrderStatus());
    }

    @Test
    @DisplayName("US4.1 - Cancelled order cannot be modified")
    void testCancelledOrderCannotBeModified() {
        order.cancelOrder();

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());

        assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.CONFIRMED));

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
    }

    @Test
    @DisplayName("US4.1 - Null status is rejected")
    void testNullStatusIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> order.updateStatus(null));

        assertEquals(OrderStatus.PENDING, order.getOrderStatus());
    }

    @Test
    @DisplayName("US2.3 - Address rejects blank street")
    void placeOrderRejectsBlankStreetAtAddressConstruction() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Address("   ", "Nablus", "Palestine")
        );
    }

    @Test
    @DisplayName("US2.3 - Address rejects blank city")
    void addressRejectsBlankCity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Address("Main Street", " ", "Palestine")
        );
    }

    @Test
    @DisplayName("US2.3 - Address rejects blank zone")
    void addressRejectsBlankZone() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Address("Main Street", "Nablus", "")
        );
    }

    @Test
    @DisplayName("US2.3 - Address rejects null fields")
    void addressRejectsNullFields() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Address(null, "Nablus", "Palestine")),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Address("Main Street", null, "Palestine")),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Address("Main Street", "Nablus", null))
        );
    }

    @Test
    @DisplayName("US2.3 - Delivery zone comparison ignores case")
    void placeOrderAcceptsMatchingZoneWithDifferentCase() {
        customer.setAddress(
                new Address("Main Street", "Nablus", "palestine"));

        order.addOrderItem(new OrderItem(burger, 2));

        assertDoesNotThrow(() -> order.placeOrder());
    }

    @Test
    @DisplayName("US2.2 - Available menu item can be ordered")
    void placeOrderAcceptsAvailableItemInRestaurantMenu() {
        order.addOrderItem(new OrderItem(burger, 2));

        assertDoesNotThrow(() -> order.placeOrder());
        assertTrue(customer.getOrders().contains(order));
    }

    @Test
    @DisplayName("US2.3 - Order exactly at minimum value is accepted")
    void placeOrderAcceptsTotalEqualToMinimum() {
        order.addOrderItem(new OrderItem(burger, 2));

        assertEquals(10.0, order.getTotal(), 0.001);
        assertDoesNotThrow(() -> order.placeOrder());
    }

    @Test
    @DisplayName("US2.2 - Invalid item prevents order placement")
    void unavailableItemPreventsOrderFromBeingRecorded() {
        MenuItem unavailable = new MenuItem(
                3L, "Pizza", "Unavailable pizza", 12.0, false);

        restaurant.addMenuItem(unavailable);
        order.addOrderItem(new OrderItem(unavailable, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> order.placeOrder());

        assertFalse(customer.getOrders().contains(order));
    }

    @Test
    @DisplayName("US4.1 - Every valid lifecycle transition succeeds")
    void everyValidLifecycleTransitionSucceeds() {
        assertDoesNotThrow(
                () -> order.updateStatus(OrderStatus.CONFIRMED));
        assertEquals(OrderStatus.CONFIRMED, order.getOrderStatus());

        assertDoesNotThrow(
                () -> order.updateStatus(OrderStatus.PREPARING));
        assertEquals(OrderStatus.PREPARING, order.getOrderStatus());

        assertDoesNotThrow(
                () -> order.updateStatus(OrderStatus.READY));
        assertEquals(OrderStatus.READY, order.getOrderStatus());

        assertDoesNotThrow(
                () -> order.updateStatus(OrderStatus.OUT_FOR_DELIVERY));
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, order.getOrderStatus());

        assertDoesNotThrow(
                () -> order.updateStatus(OrderStatus.DELIVERED));
        assertEquals(OrderStatus.DELIVERED, order.getOrderStatus());
    }

    @Test
    @DisplayName("US4.1 - Invalid transitions are rejected")
    void invalidTransitionsAreRejected() {
        assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.PREPARING));

        order.updateStatus(OrderStatus.CONFIRMED);

        assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.READY));

        order.updateStatus(OrderStatus.PREPARING);

        assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.OUT_FOR_DELIVERY));

        order.updateStatus(OrderStatus.READY);

        assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.DELIVERED));

        order.updateStatus(OrderStatus.OUT_FOR_DELIVERY);

        assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.CONFIRMED));
    }

    @Test
    @DisplayName("US4.1 - Pending order can be cancelled through status update")
    void pendingOrderCanTransitionToCancelled() {
        order.updateStatus(OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
    }

    @Test
    @DisplayName("US4.1 - Delivered order cannot change to any other status")
    void deliveredOrderRejectsAllFurtherStatusChanges() {
        order.updateStatus(OrderStatus.CONFIRMED);
        order.updateStatus(OrderStatus.PREPARING);
        order.updateStatus(OrderStatus.READY);
        order.updateStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.updateStatus(OrderStatus.DELIVERED);

        for (OrderStatus status : OrderStatus.values()) {
            assertThrows(
                    IllegalStateException.class,
                    () -> order.updateStatus(status),
                    "Expected rejection when delivered order changes to " + status);
        }
    }

    @Test
    @DisplayName("US4.1 - Cancelled order cannot change to any other status")
    void cancelledOrderRejectsAllFurtherStatusChanges() {
        order.cancelOrder();

        for (OrderStatus status : OrderStatus.values()) {
            assertThrows(
                    IllegalStateException.class,
                    () -> order.updateStatus(status),
                    "Expected rejection when cancelled order changes to " + status);
        }
    }

    @Test
    @DisplayName("US2.4 - Only pending orders can be cancelled")
    void confirmedOrderCannotBeCancelled() {
        order.updateStatus(OrderStatus.CONFIRMED);

        assertThrows(
                IllegalStateException.class,
                () -> order.cancelOrder());

        assertEquals(OrderStatus.CONFIRMED, order.getOrderStatus());
    }

    @Test
    void emptyOrderHasZeroSubtotal() {
        assertEquals(0.0, order.getTotal(), 0.001);
    }

    @Test
    void deliveryFeeAndDiscountAreStored() {
        order.setDeliveryFee(5.0);
        order.setDiscount(2.0);

        assertEquals(5.0, order.getDeliveryFee(), 0.001);
        assertEquals(2.0, order.getDiscount(), 0.001);
    }

    @Test
    void finalTotalIncludesSubtotalDeliveryFeeAndTypeSpecificFee() {
        order.addOrderItem(new OrderItem(burger, 2));
        order.setDeliveryFee(5.0);
        order.setDiscount(2.0);

        assertEquals(13.0, order.getFinalTotal(), 0.001);
    }

    @Test
    void finalTotalCanBeZero() {
        order.setDeliveryFee(0.0);
        order.setDiscount(0.0);

        assertEquals(0.0, order.getFinalTotal(), 0.001);
    }

}
