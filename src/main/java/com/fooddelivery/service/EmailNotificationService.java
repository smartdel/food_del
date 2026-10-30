package com.fooddelivery.service;


public class EmailNotificationService implements NotificationService {

    static final String SUBJECT = "Smart Food Delivery Notification";

    private final EmailService emailService;


    public EmailNotificationService(EmailService emailService) {
        if (emailService == null) {
            throw new IllegalArgumentException("EmailService cannot be null");
        }
        this.emailService = emailService;
    }


    @Override
    public void sendNotification(String recipient, String message) {
        if (recipient == null || !recipient.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Recipient must be a valid email address");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification message cannot be empty");
        }
        emailService.sendEmail(recipient.trim(), SUBJECT, message);
    }
}
