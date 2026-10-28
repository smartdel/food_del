
package com.fooddelivery.observer;

import com.fooddelivery.domain.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderNotificationSubjectTest {

    private OrderNotificationSubject subject;
    private OrderObserver observer;
    private Order order;

    @BeforeEach
    void setUp() {
        subject = new OrderNotificationSubject();
        observer = mock(OrderObserver.class);
        order = mock(Order.class);
    }

    @Test
    void attachObserverReceivesNotification() {
        subject.attach(observer);

        subject.notifyObservers(order, "Order confirmed");

        verify(observer).update(order, "Order confirmed");
    }

    @Test
    void attachNullDoesNotCauseError() {
        assertDoesNotThrow(() -> subject.attach(null));

        subject.notifyObservers(order, "Order confirmed");
        verifyNoInteractions(observer);
    }

    @Test
    void attachSameObserverTwiceNotifiesOnlyOnce() {
        subject.attach(observer);
        subject.attach(observer);

        subject.notifyObservers(order, "Order confirmed");

        verify(observer, times(1))
                .update(order, "Order confirmed");
    }

    @Test
    void detachObserverStopsNotifications() {
        subject.attach(observer);
        subject.detach(observer);

        subject.notifyObservers(order, "Order confirmed");

        verifyNoInteractions(observer);
    }

    @Test
    void detachUnknownObserverDoesNotCauseError() {
        assertDoesNotThrow(() -> subject.detach(observer));
    }

    @Test
    void notifyObserversNotifiesEveryObserver() {
        OrderObserver secondObserver = mock(OrderObserver.class);
        subject.attach(observer);
        subject.attach(secondObserver);

        subject.notifyObservers(order, "Order delivered");

        verify(observer).update(order, "Order delivered");
        verify(secondObserver).update(order, "Order delivered");
    }

    @Test
    void notifyObserversWithNoObserversDoesNotCauseError() {
        assertDoesNotThrow(
                () -> subject.notifyObservers(order, "Order confirmed"));
    }
}

