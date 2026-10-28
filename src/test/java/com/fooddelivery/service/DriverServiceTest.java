
package com.fooddelivery.service;

import com.fooddelivery.domain.Driver;
import com.fooddelivery.domain.DriverStatus;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.observer.OrderNotificationSubject;
import com.fooddelivery.strategy.DriverSelectionStrategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DriverServiceTest {

    private DriverSelectionStrategy strategy;
    private OrderNotificationSubject notificationSubject;
    private DriverService service;
    private Driver driver;
    private Order order;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        strategy = mock(DriverSelectionStrategy.class);
        notificationSubject = mock(OrderNotificationSubject.class);
        service = new DriverService(strategy, notificationSubject);

        driver = mock(Driver.class);
        when(driver.canAcceptOrder(anyDouble(), anyInt())).thenReturn(true);

        order = mock(Order.class);
        restaurant = mock(Restaurant.class);

        when(order.getRestaurant()).thenReturn(restaurant);
    }

    @Test
    void constructorRejectsNullStrategy() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DriverService(null));
    }

    @Test
    void constructorAcceptsStrategyAndNotificationSubject() {
        assertDoesNotThrow(
                () -> new DriverService(strategy, notificationSubject));
    }

    @Test
    void setStrategyRejectsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.setStrategy(null));
    }

    @Test
    void setStrategyAndGetStrategyWork() {
        DriverSelectionStrategy newStrategy =
                mock(DriverSelectionStrategy.class);

        service.setStrategy(newStrategy);

        assertSame(newStrategy, service.getStrategy());
    }

    @Test
    void assignDriverRejectsNullOrder() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignDriverToOrder(null,
                        Collections.singletonList(driver)));
    }

    @Test
    void assignDriverRejectsOrderWithoutRestaurant() {
        when(order.getRestaurant()).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignDriverToOrder(
                        order, Collections.singletonList(driver)));

        verifyNoInteractions(strategy);
    }

    @Test
    void assignDriverRejectsWhenStrategyFindsNoDriver() {
        when(strategy.selectDriver(
                anyList(), eq(restaurant))).thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> service.assignDriverToOrder(
                        order, Collections.emptyList()));

        verify(order, never()).setAssignedDriver(any());
        verifyNoInteractions(notificationSubject);
    }

    @Test
    void assignDriverRejectsDriverWhoIsNotAvailable() {
        when(strategy.selectDriver(
                anyList(), eq(restaurant))).thenReturn(driver);
        when(driver.getStatus()).thenReturn(DriverStatus.BUSY);

        assertThrows(
                IllegalStateException.class,
                () -> service.assignDriverToOrder(
                        order, Collections.singletonList(driver)));

        verify(driver, never()).setStatus(DriverStatus.BUSY);
        verify(order, never()).setAssignedDriver(any());
        verifyNoInteractions(notificationSubject);
    }

    @Test
    void assignDriverUpdatesDriverOrderAndNotification() {
        when(strategy.selectDriver(
                anyList(), eq(restaurant))).thenReturn(driver);
        when(driver.getStatus()).thenReturn(DriverStatus.AVAILABLE);

        Driver result = service.assignDriverToOrder(
                order, Collections.singletonList(driver));

        assertSame(driver, result);
        verify(driver).setStatus(DriverStatus.BUSY);
        verify(order).setAssignedDriver(driver);
        verify(notificationSubject).notifyObservers(
                order, "Driver assigned");
    }

    @Test
    void assignDriverWorksWithoutNotificationSubject() {
        DriverService serviceWithoutNotifications =
                new DriverService(strategy);

        when(strategy.selectDriver(
                anyList(), eq(restaurant))).thenReturn(driver);
        when(driver.getStatus()).thenReturn(DriverStatus.AVAILABLE);

        assertSame(
                driver,
                serviceWithoutNotifications.assignDriverToOrder(
                        order, Collections.singletonList(driver)));

        verify(driver).setStatus(DriverStatus.BUSY);
        verify(order).setAssignedDriver(driver);
    }

    @Test
    void setNotificationSubjectAllowsNull() {
        service.setNotificationSubject(null);

        when(strategy.selectDriver(
                anyList(), eq(restaurant))).thenReturn(driver);
        when(driver.getStatus()).thenReturn(DriverStatus.AVAILABLE);

        assertSame(
                driver,
                service.assignDriverToOrder(
                        order, Collections.singletonList(driver)));

        verifyNoInteractions(notificationSubject);
    }
}
