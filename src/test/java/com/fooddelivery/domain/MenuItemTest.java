
package com.fooddelivery.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuItemTest {

    @Test
    void constructorStoresValidFields() {
        MenuItem item = new MenuItem(
                1L, " Burger ", "Beef burger", 18.0, true);

        assertEquals(1L, item.getId());
        assertEquals("Burger", item.getName());
        assertEquals("Beef burger", item.getDescription());
        assertEquals(18.0, item.getPrice(), 0.001);
        assertTrue(item.isAvailable());
    }

    @Test
    void constructorRejectsInvalidIds() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                null, "Burger", "Description", 10, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                0L, "Burger", "Description", 10, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                -1L, "Burger", "Description", 10, true))
        );
    }

    @Test
    void constructorRejectsInvalidNames() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                1L, null, "Description", 10, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                1L, " ", "Description", 10, true))
        );
    }

    @Test
    void constructorRejectsInvalidPrices() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                1L, "Burger", "Description", -1, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                1L, "Burger", "Description",
                                Double.NaN, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new MenuItem(
                                1L, "Burger", "Description",
                                Double.POSITIVE_INFINITY, true))
        );
    }

    @Test
    void zeroPriceIsAllowed() {
        MenuItem item = new MenuItem(
                1L, "Free Sample", "Sample", 0, true);

        assertEquals(0.0, item.getPrice(), 0.001);
    }

    @Test
    void setPriceUpdatesPrice() {
        MenuItem item = new MenuItem(
                1L, "Burger", "Description", 10, true);

        item.setPrice(15.5);

        assertEquals(15.5, item.getPrice(), 0.001);
    }

    @Test
    void setPriceRejectsInvalidValues() {
        MenuItem item = new MenuItem(
                1L, "Burger", "Description", 10, true);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> item.setPrice(-1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> item.setPrice(Double.NaN)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> item.setPrice(Double.NEGATIVE_INFINITY))
        );

        assertEquals(10.0, item.getPrice(), 0.001);
    }

    @Test
    void setAvailableUpdatesAvailability() {
        MenuItem item = new MenuItem(
                1L, "Burger", "Description", 10, true);

        item.setAvailable(false);

        assertFalse(item.isAvailable());
    }
}
