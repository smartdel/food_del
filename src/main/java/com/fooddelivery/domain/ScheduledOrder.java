package com.fooddelivery.domain;

import com.fooddelivery.service.DateTimeService;
import java.time.LocalDateTime;

public class ScheduledOrder extends Order {

    private LocalDateTime scheduledDeliveryTime;

    public ScheduledOrder(long id, Customer customer, Restaurant restaurant, LocalDateTime scheduledDeliveryTime)
    {
        super(id, customer, restaurant);
        this.scheduledDeliveryTime = scheduledDeliveryTime;
    }

    public LocalDateTime getScheduledDeliveryTime()
    {

        return scheduledDeliveryTime;
    }

    public void setScheduledDeliveryTime(LocalDateTime scheduledDeliveryTime)
    {
        this.scheduledDeliveryTime = scheduledDeliveryTime;
    }

    @Override
    public double getTypeSpecificFee()
    {

        return 0.0;
    }

    @Override
    public void validateTypeSpecificRules(DateTimeService dateTimeService)
    {
        if (scheduledDeliveryTime == null)
        {
            throw new IllegalArgumentException("Scheduled delivery time cannot be null");
        }

        if (dateTimeService == null)
        {
            throw new IllegalArgumentException("DateTimeService cannot be null");
        }

        if (scheduledDeliveryTime.isBefore(dateTimeService.getCurrentDateTime()))
        {
            throw new IllegalArgumentException("Scheduled delivery time must be in the future");
        }
    }
}