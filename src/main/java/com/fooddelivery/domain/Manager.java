package com.fooddelivery.domain;

public class Manager {

    private final Long id;
    private final String name;
    private final String email;
    private final String password;

    public Manager(Long id, String name, String email, String password) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Manager ID must be positive");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Manager name cannot be empty");
        }

        if (email == null || email.trim().isEmpty()
                || !email.trim().matches(
                "^[^\\s@]++@[^\\s@][^\\s@.]*+\\.[^\\s@]++$")) {
            throw new IllegalArgumentException(
                    "Invalid email address");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty");
        }
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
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
}