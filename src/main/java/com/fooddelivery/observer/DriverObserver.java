package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;
import com.fooddelivery.service.NotificationService;

public class DriverObserver implements OrderObserver {

    private final NotificationService notificationService;
    private static final String OPERATIONS_EMAIL = "s12324311@stu.najah.edu";

    public DriverObserver(NotificationService notificationService)
    {
        if (notificationService == null)
            throw new IllegalArgumentException("Notification service cannot be null");

        this.notificationService = notificationService;
    }

    @Override
    public void update(Order order, String message)
    {
        if (order != null && order.getAssignedDriver() != null && message != null && !message.trim().isEmpty())
        {
            notificationService.sendNotification(OPERATIONS_EMAIL,
                    "[Driver update: " + order.getAssignedDriver().getName() + "] " + message);
        }
    }
}