package com.fooddelivery.domain;

public class MenuItem {

    private Long id;
    private String name;
    private String description;
    private double price;
    private boolean available;

    public MenuItem(Long id, String name, String description,
                    double price, boolean available) {
        this.id =  validateId(id);
        this.name = validateName(name);
        this.description = description;
        this.price = validatePrice( price);
        this.available = available;
    }
    private void valideprice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                    "Price must be finite and non-negative");
        }
    }
    public Long getId() {
        return id;
    }

    public String getName() {

        return name;
    }

    public String getDescription() {

        return description;
    }

    public double getPrice() {

        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setPrice(double price) {

        this.price = validatePrice(price);
    }

    public void setAvailable(boolean available) {

        this.available = available;
    }
    private Long validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Menu item ID must be positive");
        }

        return id;
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Menu item name cannot be empty");
        }

        return name.trim();
    }

    private double validatePrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                    "Price must be finite and non-negative");
        }

        return price;
    }
}