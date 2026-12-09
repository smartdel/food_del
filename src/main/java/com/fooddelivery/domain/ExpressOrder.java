package com.fooddelivery.domain;

import com.fooddelivery.service.DateTimeService;

public class ExpressOrder extends Order {

    private static final double EXPRESS_FEE = 5.0;

    public ExpressOrder(long id, Customer customer, Restaurant restaurant)
    {
        super(id, customer, restaurant);
    }

    @Override
    public double getTypeSpecificFee()
    {
        return EXPRESS_FEE;
    }

    @Override
    public void validateTypeSpecificRules(DateTimeService dateTimeService)
    {
        // Standard orders do not require additional type-specific validation.

    }
}