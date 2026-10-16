
package com.fooddelivery.service;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.Customer;
import com.fooddelivery.domain.Manager;
import com.fooddelivery.repository.CustomerRepository;
import com.fooddelivery.repository.ManagerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginServiceTest {

    private CustomerRepository customerRepository;
    private ManagerRepository managerRepository;
    private LoginService loginService;
    private Customer customer;
    private Manager manager;

    @BeforeEach
    void setUp() {
        customerRepository = new CustomerRepository();
        managerRepository = new ManagerRepository();

        loginService = new LoginService(
                customerRepository, managerRepository
        );

        customer = new Customer(
                1L,
                "Farah",
                "farah@example.com",
                "customer123",
                new Address("Main Street", "Nablus", "Palestine")
        );

        manager = new Manager(
                2L,
                "Manager",
                "manager@example.com",
                "manager123"
        );

        customerRepository.add(customer);
        managerRepository.add(manager);
    }

    @Test
    void loginCustomerSucceedsWithValidCredentials() {
        assertSame(
                customer,
                loginService.loginCustomer(
                        "farah@example.com", "customer123"
                )
        );
    }

    @Test
    void loginCustomerRejectsWrongPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginCustomer(
                        "farah@example.com", "wrong"
                )
        );
    }

    @Test
    void loginCustomerRejectsNullPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginCustomer(
                        "farah@example.com", null
                )
        );
    }

    @Test
    void loginCustomerRejectsUnknownEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginCustomer(
                        "unknown@example.com", "customer123"
                )
        );
    }

    @Test
    void loginCustomerRejectsNullEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginCustomer(null, "customer123")
        );
    }

    @Test
    void loginCustomerAcceptsEmailWithDifferentCaseAndWhitespace() {
        assertSame(
                customer,
                loginService.loginCustomer(
                        "  FARAH@EXAMPLE.COM  ", "customer123"
                )
        );
    }

    @Test
    void loginManagerSucceedsWithValidCredentials() {
        assertSame(
                manager,
                loginService.loginManager(
                        "manager@example.com", "manager123"
                )
        );
    }

    @Test
    void loginManagerRejectsWrongPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginManager(
                        "manager@example.com", "wrong"
                )
        );
    }

    @Test
    void loginManagerRejectsNullPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginManager(
                        "manager@example.com", null
                )
        );
    }

    @Test
    void loginManagerRejectsUnknownEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginManager(
                        "unknown@example.com", "manager123"
                )
        );
    }

    @Test
    void loginManagerRejectsNullEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loginService.loginManager(null, "manager123")
        );
    }

    @Test
    void loginManagerAcceptsEmailWithDifferentCaseAndWhitespace() {
        assertSame(
                manager,
                loginService.loginManager(
                        "  MANAGER@EXAMPLE.COM  ", "manager123"
                )
        );
    }

    @Test
    void constructorRejectsNullCustomerRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LoginService(null, managerRepository)
        );
    }

    @Test
    void constructorRejectsNullManagerRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LoginService(customerRepository, null)
        );
    }
}
