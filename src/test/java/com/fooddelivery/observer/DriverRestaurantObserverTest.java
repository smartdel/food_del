package com.fooddelivery.observer;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

class DriverRestaurantObserverTest {

    private static final String OPS_EMAIL = "s12324311@stu.najah.edu";

    private NotificationService notificationService;
    private Order order;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        order = mock(Order.class);
    }

    // ---------- DriverObserver ----------

    @Test
    void driverObserverRejectsNullService() {
        assertThrows(IllegalArgumentException.class, () -> new DriverObserver(null));
    }

    @Test
    void driverObserverNotifiesWhenDriverAssigned() {
        Driver driver = new Driver(1L, "Sami", "0599", "CAR");
        when(order.getAssignedDriver()).thenReturn(driver);

        new DriverObserver(notificationService).update(order, "Order ready");

        verify(notificationService).sendNotification(eq(OPS_EMAIL), contains("Sami"));
    }

    @Test
    void driverObserverIgnoresInvalidInput() {
        DriverObserver observer = new DriverObserver(notificationService);

        observer.update(null, "msg");

        when(order.getAssignedDriver()).thenReturn(null);
        observer.update(order, "msg");

        when(order.getAssignedDriver()).thenReturn(new Driver(1L, "Sami", "0599", "CAR"));
        observer.update(order, null);
        observer.update(order, "   ");

        verify(notificationService, never()).sendNotification(anyString(), anyString());
    }

    // ---------- RestaurantObserver ----------

    @Test
    void restaurantObserverRejectsNullService() {
        assertThrows(IllegalArgumentException.class, () -> new RestaurantObserver(null));
    }

    @Test
    void restaurantObserverNotifiesWhenRestaurantPresent() {
        Restaurant restaurant = new Restaurant(1L, "Burger House", true);
        when(order.getRestaurant()).thenReturn(restaurant);

        new RestaurantObserver(notificationService).update(order, "New order");

        verify(notificationService).sendNotification(eq(OPS_EMAIL), contains("Burger House"));
    }

    @Test
    void restaurantObserverIgnoresInvalidInput() {
        RestaurantObserver observer = new RestaurantObserver(notificationService);

        observer.update(null, "msg");

        when(order.getRestaurant()).thenReturn(null);
        observer.update(order, "msg");

        when(order.getRestaurant()).thenReturn(new Restaurant(1L, "Burger House", true));
        observer.update(order, null);
        observer.update(order, "  ");

        verify(notificationService, never()).sendNotification(anyString(), anyString());
    }
}