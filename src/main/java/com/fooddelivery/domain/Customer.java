package com.fooddelivery.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {

    private final Long id;
    private final String name;
    private final String email;
    private final String password;
    private Address address;
    private final List<Order> orders;

    public Customer(Long id, String name, String email, String password, Address address) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer name cannot be empty");
        }

        if (email == null || email.trim().isEmpty()
                || !email.trim().matches("^[^\\s@]++@[^\\s@][^\\s@.]*+\\.[^\\s@]++$")) {

            throw new IllegalArgumentException(
                    "Invalid email address");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty");
        }

        if (address == null) {
            throw new IllegalArgumentException(
                    "Address cannot be null");
        }
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.address = address;
        this.orders = new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Address getAddress() {
        return address;
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);

    }

    public void setAddress(Address address) {
        if (address == null) {
            throw new IllegalArgumentException(
                    "Address cannot be null");
        }

        this.address = address;
    }

    public void addOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null");
        }

        if (order.getCustomer() != this) {
            throw new IllegalArgumentException(
                    "Order does not belong to this customer");
        }
        orders.add(order);
    }
}