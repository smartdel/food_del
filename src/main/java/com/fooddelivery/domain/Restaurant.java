package com.fooddelivery.domain;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Restaurant {

    private Long id;
    private String name;
    private boolean open;
    private List<MenuItem> menuItems;
    private String deliveryZone;
    private double minimumOrderValue;
    private double latitude;
    private double longitude;
    private boolean peakHourPricingEnabled;
    private LocalTime peakHourStart = LocalTime.of(12, 0);
    private LocalTime peakHourEnd = LocalTime.of(14, 0);
    private double peakHourMultiplier = 1.5;
    private boolean promotionEnabled;
    private double promotionPercent = 20.0;

    public Restaurant(Long id, String name, boolean open) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Restaurant ID must be positive");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant name cannot be empty");
        }
        this.id = id;
        this.name = name.trim();
        this.open = open;
        this.menuItems = new ArrayList<>();
    }

    public Restaurant(Long id, String name, boolean open, String deliveryZone, double minimumOrderValue, double latitude, double longitude) {
        this(id, name, open);
        setDeliveryZone(deliveryZone);
        setMinimumOrderValue(minimumOrderValue);
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() {
        return id; }
    public String getName() {
        return name; }
    public boolean isOpen() {
        return open; }
    public void setOpen(boolean open) {
        this.open = open; }

    public List<MenuItem> getMenuItems() {
        return Collections.unmodifiableList(menuItems); }

    public void addMenuItem(MenuItem menuItem) {
        if (menuItem == null) {
            throw new IllegalArgumentException("Menu item cannot be null");
        }
        menuItems.add(menuItem);
    }

    public List<MenuItem> getAvailableMenuItems() {
        return menuItems.stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
    }

    public String getDeliveryZone() { return deliveryZone; }
    public void setDeliveryZone(String deliveryZone) {
        if (deliveryZone == null || deliveryZone.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery zone cannot be empty");
        }
        this.deliveryZone = deliveryZone.trim();
    }

    public double getMinimumOrderValue() {
        return minimumOrderValue; }
    public void setMinimumOrderValue(double minimumOrderValue) {
        if (minimumOrderValue < 0 || Double.isNaN(minimumOrderValue) || Double.isInfinite(minimumOrderValue)) {
            throw new IllegalArgumentException("Minimum order value must be valid and non-negative");
        }
        this.minimumOrderValue = minimumOrderValue;
    }

    public double getLatitude() {
        return latitude; }
    public void setLatitude(double latitude) {
        this.latitude = latitude; }

    public double getLongitude() {
        return longitude; }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    public boolean isPeakHourPricingEnabled() {
        return peakHourPricingEnabled; }
    public void setPeakHourPricingEnabled(boolean enabled) {
        this.peakHourPricingEnabled = enabled;
    }
    public LocalTime getPeakHourStart() {
        return peakHourStart; }
    public LocalTime getPeakHourEnd() {
        return peakHourEnd; }
    public double getPeakHourMultiplier() {
        return peakHourMultiplier; }

    public void configurePeakHourPricing(boolean enabled, LocalTime start, LocalTime end, double multiplier) {
        if (start == null || end == null || start.equals(end)) {
            throw new IllegalArgumentException("Peak-hour start and end must be different valid times");
        }
        if (!Double.isFinite(multiplier) || multiplier < 1.0) {
            throw new IllegalArgumentException("Peak-hour multiplier must be at least 1.0");
        }
        this.peakHourPricingEnabled = enabled;
        this.peakHourStart = start;
        this.peakHourEnd = end;
        this.peakHourMultiplier = multiplier;
    }

    public boolean isPeakHourNow(LocalTime time) {
        if (!peakHourPricingEnabled || time == null) return false;
        if (peakHourStart.isBefore(peakHourEnd)) {
            return !time.isBefore(peakHourStart) && time.isBefore(peakHourEnd);
        }
        return !time.isBefore(peakHourStart) || time.isBefore(peakHourEnd);
    }

    public boolean isPromotionEnabled() {
        return promotionEnabled; }
    public double getPromotionPercent() {
        return promotionPercent; }

    public void configurePromotion(boolean enabled, double percent) {
        if (!Double.isFinite(percent) || percent < 0.0 || percent > 100.0) {
            throw new IllegalArgumentException("Promotion percent must be between 0 and 100");
        }
        this.promotionEnabled = enabled;
        this.promotionPercent = percent;
    }
}