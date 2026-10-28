package com.fooddelivery.service;

import java.time.LocalDateTime;

public class SystemDateTimeService implements DateTimeService {
    @Override
    public LocalDateTime getCurrentDateTime()
    {

        return LocalDateTime.now();
    }
}