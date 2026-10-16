
package com.fooddelivery.repository;

import com.fooddelivery.domain.Manager;
import java.util.ArrayList;
import java.util.List;

public class ManagerRepository {

    private final List<Manager> managers = new ArrayList<>();



    public Manager findByEmail(String email) {
        if (email == null) {
            return null;
        }

        for (Manager manager : managers) {
            if (manager.getEmail().equalsIgnoreCase(email.trim())) {
                return manager;
            }
        }

        return null;

    }



    public void add(Manager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("manager cannot be null");
        }
        managers.add(manager);
    }
}

