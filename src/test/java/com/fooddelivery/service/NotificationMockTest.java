
package com.fooddelivery.service;

import com.fooddelivery.domain.*;
import com.fooddelivery.observer.CustomerObserver;
import com.fooddelivery.observer.OrderNotificationSubject;
import com.fooddelivery.strategy.DriverSelectionStrategy;
import com.fooddelivery.strategy.NearestDriverStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationMockTest {

    @Mock
    private NotificationService mockNotificationService; // متطلب الـ Mocking باستخدام Mockito

    private OrderNotificationSubject notificationSubject;
    private Customer testCustomer;
    private Restaurant testRestaurant;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        notificationSubject = new OrderNotificationSubject();


        CustomerObserver customerObserver = new CustomerObserver(mockNotificationService);
        notificationSubject.attach(customerObserver);


        Address address = new Address("Main St", "Ramallah", "Downtown");
        testCustomer = new Customer(1L, "Tala", "tala@test.com", "password123", address);
        testRestaurant = new Restaurant(1L, "Burger House", true, "Downtown", 15.0, 31.9, 35.2);
        testOrder = new Order(101L, testCustomer, testRestaurant);
    }

    @Test
    @DisplayName("US3.4 - Customer receives notification when driver is assigned")
    void testCustomerNotifiedWhenDriverAssigned() {

        Driver driver = new Driver(1L, "Sami", "0599123456", "Car", 31.9, 35.2);
        List<Driver> drivers = new ArrayList<>(List.of(driver));
        DriverSelectionStrategy strategy = new NearestDriverStrategy();

        DriverService driverService = new DriverService(strategy, notificationSubject);
        driverService.assignDriverToOrder(testOrder, drivers);


        assertEquals(DriverStatus.BUSY, driver.getStatus());
        assertEquals(driver, testOrder.getAssignedDriver());


        verify(mockNotificationService, times(1))
                .sendNotification("Customer", "Driver assigned");
    }

    @Test
    @DisplayName("US3.4 - Customer receives notification when order is out for delivery")
    void testCustomerNotifiedWhenOrderIsOutForDelivery() {
        testOrder.setOrderStatus(OrderStatus.OUT_FOR_DELIVERY);
        String message = "Order #101 is out for delivery!";

        notificationSubject.notifyObservers(testOrder, message);

        verify(mockNotificationService, times(1))
                .sendNotification("Customer", message);
    }

    @Test
    @DisplayName("US3.4 - Customer receives notification when order is delivered")
    void testCustomerNotifiedWhenOrderIsDelivered() {
        testOrder.setOrderStatus(OrderStatus.DELIVERED);
        String message = "Order #101 has been delivered!";

        notificationSubject.notifyObservers(testOrder, message);

        verify(mockNotificationService, times(1))
                .sendNotification("Customer", message);
    }

    @Test
    @DisplayName("US3.3 - No notification sent if order or customer is null")
    void testNoNotificationSentIfOrderInvalid() {
        CustomerObserver customerObserver = new CustomerObserver(mockNotificationService);
        customerObserver.update(null, "Test message");

        verifyNoInteractions(mockNotificationService);
    }
}