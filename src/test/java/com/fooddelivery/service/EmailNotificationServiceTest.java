package com.fooddelivery.service;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.observer.CustomerObserver;
import com.fooddelivery.observer.OrderNotificationSubject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class EmailNotificationServiceTest {

    @Test
    void notificationIsSentAsEmail() {
        EmailService mockEmailService = mock(EmailService.class);
        EmailNotificationService service = new EmailNotificationService(mockEmailService);

        service.sendNotification("tala@test.com", "Order #101 has been delivered!");

        verify(mockEmailService, times(1)).sendEmail(
                eq("tala@test.com"),
                eq("Smart Food Delivery Notification"),
                contains("delivered"));
    }

    @Test
    void orderStatusChangeEmailsTheCustomerThroughTheObserver() {
        EmailService mockEmailService = mock(EmailService.class);
        OrderNotificationSubject subject = new OrderNotificationSubject();
        subject.attach(new CustomerObserver(new EmailNotificationService(mockEmailService)));

        Customer customer = new Customer(1L, "Tala", "tala@test.com", "password123",
                new Address("Main St", "Nablus", "Nablus"));
        Restaurant restaurant = new Restaurant(1L, "Burger House", true);
        Order order = new Order(101L, customer, restaurant);

        subject.notifyObservers(order, "Order #101 is out for delivery!");

        verify(mockEmailService, times(1)).sendEmail(
                eq("tala@test.com"),
                eq("Smart Food Delivery Notification"),
                contains("out for delivery"));
    }

    @Test
    void invalidRecipientIsRejectedBeforeSending() {
        EmailService mockEmailService = mock(EmailService.class);
        EmailNotificationService service = new EmailNotificationService(mockEmailService);

        assertThrows(IllegalArgumentException.class, () -> service.sendNotification("Customer", "hello"));
        assertThrows(IllegalArgumentException.class, () -> service.sendNotification(null, "hello"));

        verifyNoInteractions(mockEmailService);
    }

    @Test
    void blankMessageIsRejectedBeforeSending() {
        EmailService mockEmailService = mock(EmailService.class);
        EmailNotificationService service = new EmailNotificationService(mockEmailService);

        assertThrows(IllegalArgumentException.class, () -> service.sendNotification("tala@test.com", "  "));
        assertThrows(IllegalArgumentException.class, () -> service.sendNotification("tala@test.com", null));

        verifyNoInteractions(mockEmailService);
    }

    @Test
    void constructorRejectsNullEmailService() {
        assertThrows(IllegalArgumentException.class, () -> new EmailNotificationService(null));
    }
}
