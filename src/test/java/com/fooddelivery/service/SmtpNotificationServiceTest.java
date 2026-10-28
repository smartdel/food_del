package com.fooddelivery.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SmtpNotificationServiceTest {
    @Test
    void rejectsInvalidSmtpConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new SmtpNotificationService("", 587, "user", "secret", "sender@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new SmtpNotificationService("smtp.example.com", 70000, "user", "secret", "sender@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new SmtpNotificationService("smtp.example.com", 587, "user", "secret", "not-an-email"));
        assertThrows(IllegalArgumentException.class, () -> new SmtpNotificationService("smtp.example.com", 587, "user", "secret", "sender@example.com", null));
    }

    @Test
    void delegatesValidEmailToMockedTransport() {
        MailSender sender = mock(MailSender.class);
        SmtpNotificationService service = new SmtpNotificationService(
                "smtp.example.com", 587, "sender", "secret", "sender@example.com", sender);
        service.sendNotification("recipient@example.com", "Order delivered");
        verify(sender).send("smtp.example.com", 587, "sender", "secret", "sender@example.com",
                "recipient@example.com", "Smart Food Delivery Notification", "Order delivered");
    }

    @Test
    void rejectsInvalidRecipientBeforeTransport() {
        MailSender sender = mock(MailSender.class);
        SmtpNotificationService service = new SmtpNotificationService(
                "smtp.example.com", 587, "sender", "secret", "sender@example.com", sender);
        assertThrows(IllegalArgumentException.class, () -> service.sendNotification("bad-recipient", "hello"));
        verifyNoInteractions(sender);
    }

    @Test
    void rejectsBlankMessageBeforeTransport() {
        MailSender sender = mock(MailSender.class);
        SmtpNotificationService service = new SmtpNotificationService(
                "smtp.example.com", 587, "sender", "secret", "sender@example.com", sender);
        assertThrows(IllegalArgumentException.class, () -> service.sendNotification("recipient@example.com", "  "));
        verifyNoInteractions(sender);
    }
}
