package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;

public interface OrderObserver {
    void update(Order order, String message);
}
