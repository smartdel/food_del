
package com.fooddelivery.service;

import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantServiceTest {

    private RestaurantRepository repository;
    private RestaurantService service;
    private Restaurant openRestaurant;
    private Restaurant closedRestaurant;

    @BeforeEach
    void setUp() {
        repository = new RestaurantRepository();
        service = new RestaurantService(repository);

        openRestaurant =
                new Restaurant(1L, "Pizza House", true);

        closedRestaurant =
                new Restaurant(2L, "Burger House", false);

        openRestaurant.addMenuItem(
                new MenuItem(1L, "Margherita",
                        "Cheese pizza", 18.0, true));

        openRestaurant.addMenuItem(
                new MenuItem(2L, "Unavailable Pizza",
                        "Currently unavailable", 25.0, false));

        repository.add(openRestaurant);
        repository.add(closedRestaurant);
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RestaurantService(null)
        );
    }

    @Test
    void getOpenRestaurantsHidesClosedRestaurants() {
        List<Restaurant> result =
                service.getOpenRestaurants();

        assertEquals(1, result.size());
        assertSame(openRestaurant, result.get(0));
    }

    @Test
    void getOpenRestaurantsReturnsEmptyListWhenAllAreClosed() {
        openRestaurant.setOpen(false);

        assertTrue(service.getOpenRestaurants().isEmpty());
    }

    @Test
    void getAvailableMenuItemsHidesUnavailableItems() {
        List<MenuItem> result =
                service.getAvailableMenuItems(1L);

        assertEquals(1, result.size());
        assertEquals("Margherita", result.get(0).getName());
    }

    @Test
    void availableMenuItemHasCorrectPrice() {
        List<MenuItem> result =
                service.getAvailableMenuItems(1L);

        assertEquals(18.0, result.get(0).getPrice(), 0.001);
    }

    @Test
    void getAvailableMenuItemsRejectsUnknownRestaurant() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getAvailableMenuItems(99L)
        );
    }

    @Test
    void getAvailableMenuItemsRejectsNullRestaurantId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getAvailableMenuItems(null)
        );
    }

    @Test
    void getAvailableMenuItemsReturnsEmptyListWhenNoItemsAvailable() {
        openRestaurant.getMenuItems().get(0).setAvailable(false);

        assertTrue(
                service.getAvailableMenuItems(1L).isEmpty()
        );
    }
}
