
package com.fooddelivery.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ManagerTest {

    private Manager createManager() {
        return new Manager(
                1L, "Manager", "manager@example.com", "password"
        );
    }

    @Test
    void getId() {
        assertEquals(1L, createManager().getId());
    }

    @Test
    void getName() {
        assertEquals("Manager", createManager().getName());
    }

    @Test
    void getEmail() {
        assertEquals("manager@example.com", createManager().getEmail());
    }

    @Test
    void getPassword() {
        assertEquals("password", createManager().getPassword());
    }

    @Test
    void constructorRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(null, "Manager",
                        "manager@example.com", "password")
        );
    }

    @Test
    void constructorRejectsZeroOrNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(0L, "Manager",
                        "manager@example.com", "password")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(-1L, "Manager",
                        "manager@example.com", "password")
        );
    }

    @Test
    void constructorRejectsNullOrBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(1L, null,
                        "manager@example.com", "password")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(1L, "   ",
                        "manager@example.com", "password")
        );
    }

    @Test
    void constructorRejectsInvalidEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(1L, "Manager", null, "password")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(1L, "Manager", "   ", "password")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(1L, "Manager", "invalid-email", "password")
        );
    }

    @Test
    void constructorRejectsNullOrEmptyPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(1L, "Manager",
                        "manager@example.com", null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Manager(1L, "Manager",
                        "manager@example.com", "")
        );
    }
}
