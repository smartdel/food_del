package com.fooddelivery.service;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;


public class EmailService {

    private static final String DEFAULT_HOST = "smtp.gmail.com";
    private static final int DEFAULT_PORT = 587;
    private static final String SMTP_TIMEOUT_MS = "10000";
    private final String username;
    private final String password;
    private final String host;
    private final int port;


    public EmailService(String username, String password) {
        this(username, password, DEFAULT_HOST, DEFAULT_PORT);
    }


    public EmailService(String username, String password, String host, int port) {
        this.username = username;
        this.password = password;
        this.host = host;
        this.port = port;
    }


    public static EmailService fromDotenv() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        String user = dotenv.get("EMAIL_USERNAME");
        String pass = dotenv.get("EMAIL_PASSWORD");
        if (user == null || user.isBlank() || pass == null || pass.isBlank()) {
            throw new IllegalStateException(
                    "EMAIL_USERNAME / EMAIL_PASSWORD not found in the .env file");
        }
        return new EmailService(user.trim(), pass.trim());
    }

    public void sendEmail(String to, String subject, String body) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", Integer.toString(port));
        props.put("mail.smtp.connectiontimeout", SMTP_TIMEOUT_MS);
        props.put("mail.smtp.timeout", SMTP_TIMEOUT_MS);
        props.put("mail.smtp.writetimeout", SMTP_TIMEOUT_MS);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);

            System.out.println("Email sent successfully to " + to);
        } catch (MessagingException e) {
            throw new NotificationDeliveryException("Failed to send email", e);
        }
    }

    public static void main(String[] args) {
        EmailService emailService = fromDotenv();
        emailService.sendEmail(emailService.username,
                "Food Delivery test", "If you can read this, e-mail sending works.");
    }
}
