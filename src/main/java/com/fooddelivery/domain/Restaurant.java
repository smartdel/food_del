package com.fooddelivery.domain;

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

    public Long getId() { return id; }
    public String getName() { return name; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }

    public List<MenuItem> getMenuItems() { return Collections.unmodifiableList(menuItems); }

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

    public double getMinimumOrderValue() { return minimumOrderValue; }
    public void setMinimumOrderValue(double minimumOrderValue) {
        if (minimumOrderValue < 0 || Double.isNaN(minimumOrderValue) || Double.isInfinite(minimumOrderValue)) {
            throw new IllegalArgumentException("Minimum order value must be valid and non-negative");
        }
        this.minimumOrderValue = minimumOrderValue;
    }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}