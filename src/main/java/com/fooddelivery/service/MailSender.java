package com.fooddelivery.service;

public interface MailSender {
    void send(String host, int port, String username, String password, String fromAddress,
              String recipient, String subject, String message);
}