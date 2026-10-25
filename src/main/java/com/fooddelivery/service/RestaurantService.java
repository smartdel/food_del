
package com.fooddelivery.service;

import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.repository.RestaurantRepository;

import java.util.List;
import java.util.stream.Collectors;


public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        if (restaurantRepository == null) {
            throw new IllegalArgumentException(
                    "Restaurant repository cannot be null");
        }

        this.restaurantRepository = restaurantRepository;
    }

    public List<Restaurant> getOpenRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .filter(Restaurant::isOpen)
                .collect(Collectors.toList());
    }


    public List<MenuItem> getAvailableMenuItems(Long restaurantId) {
        Restaurant restaurant =
                restaurantRepository.findById(restaurantId);

        if (restaurant == null) {
            throw new IllegalArgumentException(
                    "Restaurant not found");
        }

        return restaurant.getAvailableMenuItems();
    }
}
