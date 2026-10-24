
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
        Address invalidAddress = new Address("", "Nablus", "Palestine");
        customer.setAddress(invalidAddress);

        order.addOrderItem(new OrderItem(burger, 2));

        assertThrows(
                IllegalArgumentException.class,
                () -> order.placeOrder()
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
    @DisplayName("US4.1 - Test valid order status transitions")
    void testValidStatusTransitions() {

        Address address = new Address("Main St", "Ramallah", "Downtown");
        Customer customer = new Customer(1L, "Tala", "tala@test.com", "pass123", address);
        Restaurant restaurant = new Restaurant(1L, "Burger House", true, "Downtown", 10.0, 31.9, 35.2);
        Order order = new Order(101L, customer, restaurant);


        assertEquals(OrderStatus.PENDING, order.getOrderStatus());


        order.updateStatus(OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.getOrderStatus());

        order.updateStatus(OrderStatus.PREPARING);
        assertEquals(OrderStatus.PREPARING, order.getOrderStatus());

        order.updateStatus(OrderStatus.READY);
        assertEquals(OrderStatus.READY, order.getOrderStatus());

        order.updateStatus(OrderStatus.OUT_FOR_DELIVERY);
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, order.getOrderStatus());

        order.updateStatus(OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, order.getOrderStatus());
    }

    @Test
    @DisplayName("US4.1 - Test invalid status transition is rejected")
    void testInvalidStatusTransition() {
        Address address = new Address("Main St", "Ramallah", "Downtown");
        Customer customer = new Customer(1L, "Tala", "tala@test.com", "pass123", address);
        Restaurant restaurant = new Restaurant(1L, "Burger House", true, "Downtown", 10.0, 31.9, 35.2);
        Order order = new Order(101L, customer, restaurant);


        assertThrows(IllegalStateException.class, () -> {
            order.updateStatus(OrderStatus.DELIVERED);
        });
    }

    @Test
    @DisplayName("US4.1 - Test delivered order cannot be modified")
    void testDeliveredOrderCannotBeModified() {
        Address address = new Address("Main St", "Ramallah", "Downtown");
        Customer customer = new Customer(1L, "Tala", "tala@test.com", "pass123", address);
        Restaurant restaurant = new Restaurant(1L, "Burger House", true, "Downtown", 10.0, 31.9, 35.2);
        Order order = new Order(101L, customer, restaurant);


        order.setOrderStatus(OrderStatus.DELIVERED);


        assertThrows(IllegalStateException.class, () -> {
            order.updateStatus(OrderStatus.CANCELLED);
        });
    }
}
