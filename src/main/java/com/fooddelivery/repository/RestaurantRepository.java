
package com.fooddelivery.repository;

import com.fooddelivery.domain.Restaurant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class RestaurantRepository {

    private final List<Restaurant> restaurants = new ArrayList<>();

    public void add(Restaurant restaurant) {
        if (restaurant == null) {
            throw new IllegalArgumentException(
                    "Restaurant cannot be null");
        }

        restaurants.add(restaurant);
    }

    public List<Restaurant> findAll() {

        return Collections.unmodifiableList(restaurants);
    }
    public Restaurant findById(Long id) {
        if (id == null) {
            return null;
        }

        for (Restaurant restaurant : restaurants) {
            if (id.equals(restaurant.getId())) {
                return restaurant;
            }
        }

        return null;
    }
}

