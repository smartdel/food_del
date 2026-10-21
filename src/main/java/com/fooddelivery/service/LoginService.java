
package com.fooddelivery.service;

import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.Manager;
import com.fooddelivery.repository.CustomerRepository;
import com.fooddelivery.repository.ManagerRepository;

public class LoginService {

    private final CustomerRepository customerRepository;
    private final ManagerRepository managerRepository;

    public LoginService(CustomerRepository customerRepository,
                        ManagerRepository managerRepository)
    {
        if (customerRepository == null || managerRepository == null)
        {
            throw new IllegalArgumentException("Repositories cannot be null");
        }

        this.customerRepository = customerRepository;
        this.managerRepository = managerRepository;
    }

    public Customer loginCustomer(String email, String password)
    {
        Customer customer = customerRepository.findByEmail(email);

        if (customer == null || password == null || !customer.getPassword().equals(password))
        {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return customer;
    }

    public Manager loginManager(String email, String password)
    {
        Manager manager = managerRepository.findByEmail(email);

        if (manager == null || password == null || !manager.getPassword().equals(password))
        {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return manager;
    }
}
