package com.fooddelivery.domain;

import java.util.ArrayList;
import java.util.List;

public class Restaurant {

    private Long id;
    private String name;
    private boolean open;
    private List<MenuItem> menuItems;

    public Restaurant(Long id, String name, boolean open) {
        this.id = id;
        this.name = name;
        this.open = open;
        this.menuItems = new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isOpen() {
        return open;
    }

    public List<MenuItem> getMenuItems() {
        return menuItems;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public void addMenuItem(MenuItem menuItem) {
        menuItems.add(menuItem);
    }

    public List<MenuItem> getAvailableMenuItems() {
        return menuItems.stream()
                .filter(MenuItem::isAvailable)
                .toList();
    }
}