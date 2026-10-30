package com.fooddelivery.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class EmailServiceTest {

    @Test
    void connectionFailureIsReportedAsNotificationDeliveryException() {
        EmailService service = new EmailService("sender@test.com", "secret", "localhost", 1);

        assertThrows(NotificationDeliveryException.class,
                () -> service.sendEmail("to@test.com", "Subject", "Body"));
    }
}
