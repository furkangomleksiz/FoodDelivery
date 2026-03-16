package com.fooddelivery.restaurant.service;

import com.fooddelivery.restaurant.domain.MenuItem;
import com.fooddelivery.restaurant.domain.Restaurant;
import com.fooddelivery.restaurant.dto.MenuItemResponse;
import com.fooddelivery.restaurant.dto.RestaurantResponse;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RestaurantService {


    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                           MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public List<RestaurantResponse> getAllRestaurants() {
        log.info("Fetching all active restaurants");
        List<Restaurant> restaurants = restaurantRepository.findByActiveTrue();
        return restaurants.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurant(UUID id) {
        log.info("Fetching restaurant: {}", id);
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Restaurant not found: " + id));
        return mapToResponse(restaurant);
    }

    public List<MenuItemResponse> getRestaurantMenu(UUID restaurantId) {
        log.info("Fetching menu for restaurant: {}", restaurantId);
        
        // Verify restaurant exists
        restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new RuntimeException("Restaurant not found: " + restaurantId));
        
        List<MenuItem> menuItems = menuItemRepository.findByRestaurantIdAndAvailableTrue(restaurantId);
        return menuItems.stream()
            .map(this::mapToMenuItemResponse)
            .collect(Collectors.toList());
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setDescription(restaurant.getDescription());
        response.setCuisine(restaurant.getCuisine());
        response.setImageUrl(restaurant.getImageUrl());
        response.setActive(restaurant.getActive());
        response.setCreatedAt(restaurant.getCreatedAt());
        return response;
    }

    private MenuItemResponse mapToMenuItemResponse(MenuItem item) {
        MenuItemResponse response = new MenuItemResponse();
        response.setId(item.getId());
        response.setName(item.getName());
        response.setDescription(item.getDescription());
        response.setPrice(item.getPrice());
        response.setImageUrl(item.getImageUrl());
        response.setAvailable(item.getAvailable());
        return response;
    }
}
