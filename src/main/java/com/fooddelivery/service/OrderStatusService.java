
package com.fooddelivery.service;

import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.observer.OrderNotificationSubject;


public class OrderStatusService {

    private final OrderNotificationSubject notificationSubject;


    public OrderStatusService(
            OrderNotificationSubject notificationSubject) {

        if (notificationSubject == null) {
            throw new IllegalArgumentException(
                    "Notification subject cannot be null");
        }

        this.notificationSubject = notificationSubject;
    }


    public void updateOrderStatus(
            Order order, OrderStatus newStatus) {

        if (order == null || newStatus == null) {
            throw new IllegalArgumentException(
                    "Order and new status cannot be null");
        }

        order.updateStatus(newStatus);

        notificationSubject.notifyObservers(
                order,
                "Order #" + order.getid()
                        + " status changed to " + newStatus);
    }
}
