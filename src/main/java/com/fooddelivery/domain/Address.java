package com.fooddelivery.domain;

public class Address {

    private String street;
    private String city;
    private String zone;

    public Address(String street, String city, String zone) {
        this.street = validateField(street,"street");
        this.city = validateField(city,"city");
        this.zone = validateField(zone,"zone");
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = validateField(street,"street");
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = validateField(city, "City");

    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = validateField(zone, "Zone");

    }

    @Override
    public String toString() {
        return street + ", " + city + ", " + zone;
    }

    private String validateField(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty");
        }

        return value.trim();
    }
}