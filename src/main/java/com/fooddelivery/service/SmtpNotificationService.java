package com.fooddelivery.service;

public class SmtpNotificationService implements NotificationService {
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String fromAddress;
    private final MailSender mailSender;

    public SmtpNotificationService() {
        this(requiredEnv("FOODDELIVERY_SMTP_HOST"), parsePort(System.getenv("FOODDELIVERY_SMTP_PORT")),
                requiredEnv("FOODDELIVERY_SMTP_USERNAME"), requiredEnv("FOODDELIVERY_SMTP_PASSWORD"),
                requiredEnv("FOODDELIVERY_SMTP_FROM"), new JakartaMailSender());
    }

    public SmtpNotificationService(String host, int port, String username, String password, String fromAddress) {
        this(host, port, username, password, fromAddress, new JakartaMailSender());
    }

    public SmtpNotificationService(String host, int port, String username, String password,
                                   String fromAddress, MailSender mailSender) {
        if (isBlank(host) || port < 1 || port > 65535 || isBlank(username)
                || isBlank(password) || !isEmail(fromAddress) || mailSender == null) {
            throw new IllegalArgumentException("Invalid SMTP configuration");
        }
        this.host = host.trim();
        this.port = port;
        this.username = username.trim();
        this.password = password;
        this.fromAddress = fromAddress.trim();
        this.mailSender = mailSender;
    }

    @Override
    public void sendNotification(String recipient, String message) {
        if (!isEmail(recipient)) {
            throw new IllegalArgumentException("Recipient must be a valid email address");
        }
        if (isBlank(message)) {
            throw new IllegalArgumentException("Notification message cannot be empty");
        }

        mailSender.send(host, port, username, password, fromAddress, recipient,
                "Smart Food Delivery Notification", message);
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (isBlank(value)) {
            throw new IllegalStateException("Missing required environment variable: " + name);
        }
        return value;
    }

    private static int parsePort(String value) {
        try {
            return Integer.parseInt(value == null ? "587" : value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("FOODDELIVERY_SMTP_PORT must be a number", exception);
        }
    }

    private static boolean isEmail(String value) {
        return value != null && value.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
