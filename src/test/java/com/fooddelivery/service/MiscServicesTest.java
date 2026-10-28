package com.fooddelivery.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MiscServicesTest {

    @Test
    void systemDateTimeServiceReturnsCurrentTime() {
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        LocalDateTime now = new SystemDateTimeService().getCurrentDateTime();
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertNotNull(now);
        assertFalse(now.isBefore(before));
        assertFalse(now.isAfter(after));
    }

    @Test
    void notificationDeliveryExceptionKeepsMessageAndCause() {
        Throwable cause = new RuntimeException("boom");
        NotificationDeliveryException exception =
                new NotificationDeliveryException("failed", cause);

        assertEquals("failed", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    void jakartaMailSenderWrapsConnectionFailure() {
        // Port 1 on localhost refuses the connection, so no real e-mail is ever sent.
        JakartaMailSender sender = new JakartaMailSender();

        assertThrows(NotificationDeliveryException.class, () ->
                sender.send("localhost", 1, "user", "pass",
                        "from@test.com", "to@test.com", "Subject", "Body"));
    }
}