package com.fooddelivery.domain;

import com.fooddelivery.service.DateTimeService;

public class StandardOrder extends Order {

    public StandardOrder(long id, Customer customer, Restaurant restaurant) {
        super(id, customer, restaurant);
    }

    @Override
    public double getTypeSpecificFee()
    {
        return 0.0;
    }

    @Override
    public void validateTypeSpecificRules(DateTimeService dateTimeService)
    {
        // Standard orders do not require additional type-specific validation.

    }
}