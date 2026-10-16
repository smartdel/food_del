
package com.fooddelivery.repository;

import com.fooddelivery.domain.Address;
import com.fooddelivery.domain.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerRepositoryTest {

    private CustomerRepository repository;
    private Customer customer;

    @BeforeEach
    void setUp() {
        repository = new CustomerRepository();

        customer = new Customer(
                1L,
                "Farah",
                "farah@example.com",
                "password",
                new Address("Main Street", "Nablus", "Palestine")
        );
    }

    @Test
    void addCustomerAndFindItByEmail() {
        repository.add(customer);

        assertSame(customer,
                repository.findByEmail("farah@example.com"));
    }

    @Test
    void addRejectsNullCustomer() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(null)
        );
    }

    @Test
    void findByEmailIgnoresEmailCase() {
        repository.add(customer);

        assertSame(customer,
                repository.findByEmail("FARAH@EXAMPLE.COM"));
    }

    @Test
    void findByEmailTrimsWhitespace() {
        repository.add(customer);

        assertSame(customer,
                repository.findByEmail("  farah@example.com  "));
    }

    @Test
    void findByEmailReturnsNullForUnknownEmail() {
        repository.add(customer);

        assertNull(repository.findByEmail("unknown@example.com"));
    }

    @Test
    void findByEmailReturnsNullForNullEmail() {
        repository.add(customer);

        assertNull(repository.findByEmail(null));
    }

    @Test
    void findByEmailReturnsNullWhenRepositoryIsEmpty() {
        assertNull(repository.findByEmail("farah@example.com"));
    }
}
