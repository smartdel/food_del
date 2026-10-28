
package com.fooddelivery.service;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.observer.OrderNotificationSubject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderStatusServiceTest {

    private OrderNotificationSubject subject;
    private OrderStatusService service;
    private Order order;

    @BeforeEach
    void setUp() {
        subject = mock(OrderNotificationSubject.class);
        service = new OrderStatusService(subject);

        Customer customer = new Customer(
                1L,
                "Farah",
                "farah@example.com",
                "password123",
                new Address("Main Street", "Nablus", "Palestine"));

        Restaurant restaurant = new Restaurant(
                1L,
                "Food House",
                true,
                "Palestine",
                0.0,
                32.2,
                35.3);

        order = new Order(101L, customer, restaurant);
    }

    @Test
    void constructorRejectsNullSubject() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderStatusService(null));
    }

    @Test
    void updateStatusRejectsNullOrder() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateOrderStatus(
                        null, OrderStatus.CONFIRMED));

        verifyNoInteractions(subject);
    }

    @Test
    void updateStatusRejectsNullStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateOrderStatus(order, null));

        assertEquals(OrderStatus.PENDING, order.getOrderStatus());
        verifyNoInteractions(subject);
    }

    @Test
    void validTransitionUpdatesStatusAndNotifiesObservers() {
        service.updateOrderStatus(order, OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, order.getOrderStatus());

        verify(subject).notifyObservers(
                order,
                "Order #101 status changed to CONFIRMED");
    }

    @Test
    void invalidTransitionDoesNotNotifyObservers() {
        assertThrows(
                IllegalStateException.class,
                () -> service.updateOrderStatus(
                        order, OrderStatus.DELIVERED));

        assertEquals(OrderStatus.PENDING, order.getOrderStatus());
        verifyNoInteractions(subject);
    }

    @Test
    void deliveredOrderCannotBeModified() {
        order.updateStatus(OrderStatus.CONFIRMED);
        order.updateStatus(OrderStatus.PREPARING);
        order.updateStatus(OrderStatus.READY);
        order.updateStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.updateStatus(OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getOrderStatus());

        assertThrows(
                IllegalStateException.class,
                () -> service.updateOrderStatus(
                        order, OrderStatus.PREPARING));

        verifyNoInteractions(subject);
    }

    @Test
    void cancelledOrderCannotBeModified() {
        order.cancelOrder();

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());

        assertThrows(
                IllegalStateException.class,
                () -> service.updateOrderStatus(
                        order, OrderStatus.CONFIRMED));

        verifyNoInteractions(subject);
    }
}
