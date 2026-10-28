package com.fooddelivery.service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class JakartaMailSender implements MailSender {
    @Override
    public void send(String host, int port, String username, String password, String fromAddress,
                     String recipient, String subject, String message) {
        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", Integer.toString(port));
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");
        Session session = Session.getInstance(properties, new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        try {
            Message email = new MimeMessage(session);
            email.setFrom(new InternetAddress(fromAddress));
            email.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient, true));
            email.setSubject(subject);
            email.setText(message);
            Transport.send(email);
        } catch (MessagingException exception) {
            throw new NotificationDeliveryException("Unable to send notification email", exception);
        }
    }
}
