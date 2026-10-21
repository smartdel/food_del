
package com.fooddelivery.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantTest {

    private Restaurant restaurant;
    private MenuItem availableItem;
    private MenuItem unavailableItem;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant(1L, "Pizza House", true);

        availableItem = new MenuItem(
                1L, "Margherita", "Cheese pizza", 18.0, true);

        unavailableItem = new MenuItem(
                2L, "Pepperoni", "Pepperoni pizza", 25.0, false);
    }

    @Test
    void constructorSetsRestaurantFields() {
        assertEquals(1L, restaurant.getId());
        assertEquals("Pizza House", restaurant.getName());
        assertTrue(restaurant.isOpen());
    }

    @Test
    void setOpenChangesRestaurantStatus() {
        restaurant.setOpen(false);
        assertFalse(restaurant.isOpen());

        restaurant.setOpen(true);
        assertTrue(restaurant.isOpen());
    }

    @Test
    void addMenuItemAddsItemToMenu() {
        restaurant.addMenuItem(availableItem);

        assertEquals(1, restaurant.getMenuItems().size());
        assertSame(availableItem, restaurant.getMenuItems().get(0));
    }

    @Test
    void addNullMenuItemThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.addMenuItem(null)
        );
    }

    @Test
    void getMenuItemsReturnsUnmodifiableList() {
        restaurant.addMenuItem(availableItem);

        List<MenuItem> items = restaurant.getMenuItems();

        assertThrows(
                UnsupportedOperationException.class,
                () -> items.add(unavailableItem)
        );
    }

    @Test
    void getAvailableMenuItemsReturnsOnlyAvailableItems() {
        restaurant.addMenuItem(availableItem);
        restaurant.addMenuItem(unavailableItem);

        List<MenuItem> availableItems =
                restaurant.getAvailableMenuItems();

        assertEquals(1, availableItems.size());
        assertSame(availableItem, availableItems.get(0));
    }

    @Test
    void getAvailableMenuItemsReturnsEmptyListWhenNoneAvailable() {
        restaurant.addMenuItem(unavailableItem);

        assertTrue(restaurant.getAvailableMenuItems().isEmpty());
    }

    @Test
    void getAvailableMenuItemsReflectsAvailabilityChanges() {
        restaurant.addMenuItem(availableItem);

        assertEquals(1, restaurant.getAvailableMenuItems().size());

        availableItem.setAvailable(false);

        assertTrue(restaurant.getAvailableMenuItems().isEmpty());
    }

    @Test
    void setDeliveryZoneStoresZone() {
        restaurant.setDeliveryZone("North");

        assertEquals("North", restaurant.getDeliveryZone());
    }

    @Test
    void setNullDeliveryZoneThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setDeliveryZone(null)
        );
    }

    @Test
    void setBlankDeliveryZoneThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setDeliveryZone("   ")
        );
    }

    @Test
    void setMinimumOrderValueStoresValidValue() {
        restaurant.setMinimumOrderValue(30.0);

        assertEquals(30.0, restaurant.getMinimumOrderValue(), 0.001);
    }

    @Test
    void setZeroMinimumOrderValueIsAllowed() {
        restaurant.setMinimumOrderValue(0.0);

        assertEquals(0.0, restaurant.getMinimumOrderValue(), 0.001);
    }

    @Test
    void setNegativeMinimumOrderValueThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setMinimumOrderValue(-1.0)
        );
    }

    @Test
    void setNaNMinimumOrderValueThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setMinimumOrderValue(Double.NaN)
        );
    }

    @Test
    void setInfiniteMinimumOrderValueThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setMinimumOrderValue(Double.POSITIVE_INFINITY)
        );
    }
}

