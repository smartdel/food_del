
package com.fooddelivery.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    private Address address;
    private Customer customer;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        address = new Address("Main Street", "Nablus", "Palestine");
        customer = new Customer(
                1L, "Farah", "farah@example.com", "password", address
        );
        restaurant = new Restaurant(1L, "Food House", true);
    }

    @Test
    void getId() {
        assertEquals(1L, customer.getId());
    }

    @Test
    void getName() {
        assertEquals("Farah", customer.getName());
    }

    @Test
    void getEmail() {
        assertEquals("farah@example.com", customer.getEmail());
    }

    @Test
    void getPassword() {
        assertEquals("password", customer.getPassword());
    }

    @Test
    void getAddress() {
        assertSame(address, customer.getAddress());
    }

    @Test
    void getOrdersInitiallyReturnsEmptyList() {
        assertNotNull(customer.getOrders());
        assertTrue(customer.getOrders().isEmpty());
    }

    @Test
    void getOrdersDoesNotAllowExternalModification() {
        List<Order> orders = customer.getOrders();

        assertThrows(
                UnsupportedOperationException.class,
                () -> orders.add(new Order(1L, customer, restaurant))
        );
    }

    @Test
    void setAddressUpdatesAddress() {
        Address newAddress =
                new Address("New Street", "Ramallah", "Zone B");

        customer.setAddress(newAddress);

        assertSame(newAddress, customer.getAddress());
    }

    @Test
    void setAddressRejectsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> customer.setAddress(null)
        );
    }

    @Test
    void addOrderAddsOrderToHistory() {
        Order order = new Order(1L, customer, restaurant);

        customer.addOrder(order);

        assertEquals(1, customer.getOrders().size());
        assertSame(order, customer.getOrders().get(0));
    }

    @Test
    void addOrderRejectsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> customer.addOrder(null)
        );
    }

    @Test
    void addOrderRejectsOrderBelongingToAnotherCustomer() {
        Customer anotherCustomer = new Customer(
                2L, "Sara", "sara@example.com", "password",
                new Address("Other Street", "Nablus", "Palestine")
        );

        Order anotherCustomerOrder =
                new Order(2L, anotherCustomer, restaurant);

        assertThrows(
                IllegalArgumentException.class,
                () -> customer.addOrder(anotherCustomerOrder)
        );

        assertTrue(customer.getOrders().isEmpty());
    }

    @Test
    void constructorRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(null, "Farah", "farah@example.com",
                        "password", address)
        );
    }

    @Test
    void constructorRejectsZeroOrNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(0L, "Farah", "farah@example.com",
                        "password", address)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(-1L, "Farah", "farah@example.com",
                        "password", address)
        );
    }

    @Test
    void constructorRejectsNullOrBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, null, "farah@example.com",
                        "password", address)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, "   ", "farah@example.com",
                        "password", address)
        );
    }

    @Test
    void constructorRejectsInvalidEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, "Farah", null, "password", address)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, "Farah", "   ",
                        "password", address)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, "Farah", "not-an-email",
                        "password", address)
        );
    }

    @Test
    void constructorRejectsNullOrEmptyPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, "Farah", "farah@example.com",
                        null, address)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, "Farah", "farah@example.com",
                        "", address)
        );
    }

    @Test
    void constructorRejectsNullAddress() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(1L, "Farah", "farah@example.com",
                        "password", null)
        );
    }
}
