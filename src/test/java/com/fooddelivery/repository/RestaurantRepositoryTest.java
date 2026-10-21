
package com.fooddelivery.repository;

import com.fooddelivery.domain.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantRepositoryTest {

    private RestaurantRepository repository;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        repository = new RestaurantRepository();
        restaurant = new Restaurant(1L, "Pizza House", true);
    }

    @Test
    void addAndFindRestaurant() {
        repository.add(restaurant);

        assertSame(restaurant, repository.findById(1L));
    }

    @Test
    void addNullRestaurantThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(null)
        );
    }

    @Test
    void findByIdReturnsNullWhenNotFound() {
        assertNull(repository.findById(99L));
    }

    @Test
    void findByIdReturnsNullForNullId() {
        assertNull(repository.findById(null));
    }

    @Test
    void findAllReturnsAllRestaurants() {
        Restaurant second =
                new Restaurant(2L, "Burger House", true);

        repository.add(restaurant);
        repository.add(second);

        assertEquals(2, repository.findAll().size());
    }

    @Test
    void findAllCannotModifyInternalList() {
        repository.add(restaurant);

        List<Restaurant> restaurants = repository.findAll();

        assertThrows(
                UnsupportedOperationException.class,
                () -> restaurants.add(
                        new Restaurant(2L, "Another Restaurant", true))
        );
    }
}
