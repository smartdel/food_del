package com.fooddelivery.service;

/** Unchecked exception raised when an external notification provider fails. */
public class NotificationDeliveryException extends RuntimeException {
    public NotificationDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
