package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;
import java.util.ArrayList;
import java.util.List;

public class OrderNotificationSubject {

    private final List<OrderObserver> observers = new ArrayList<>();


    public void attach(OrderObserver observer)
    {
        if (observer != null && !observers.contains(observer))
        {
            observers.add(observer);
        }
    }


    public void detach(OrderObserver observer)
    {

        observers.remove(observer);
    }


    public void notifyObservers(Order order, String message)
    {
        for (OrderObserver observer : observers)
        {
            observer.update(order, message);
        }
    }
}