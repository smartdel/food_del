
package com.fooddelivery.repository;

import com.fooddelivery.domain.Customer;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepository {

    private final List<Customer> customers = new ArrayList<>();

    public void add(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("customer cannot be null");
        }
        customers.add(customer);
    }

    public Customer findByEmail(String email) {
        if (email == null) {
            return null;
        }

        for (Customer customer : customers) {
            if (customer.getEmail().equalsIgnoreCase(email.trim())) {
                return customer;
            }
        }

        return null;
    }
}

