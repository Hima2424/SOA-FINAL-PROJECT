
package com.fooddelivery.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.Role;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.FoodItemRepository;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.repository.UserRepository;

@Service
public class OwnerService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final FoodItemRepository foodItemRepository;
    private final OrderRepository orderRepository;

    public OwnerService(
            UserRepository userRepository,
            RestaurantRepository restaurantRepository,
            FoodItemRepository foodItemRepository,
            OrderRepository orderRepository) {

        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.foodItemRepository = foodItemRepository;
        this.orderRepository = orderRepository;
    }

    public User getOwner(Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException("Owner not found"));

        if (owner.getRole() != Role.RESTAURANT_OWNER) {
            throw new RuntimeException("User is not a restaurant owner");
        }

        return owner;
    }

    public Restaurant getMyRestaurant(Long ownerId) {

        User owner = getOwner(ownerId);

        return restaurantRepository.findAll()
                .stream()
                .filter(restaurant ->
                        restaurant.getOwner() != null
                        && restaurant.getOwner().getId().equals(owner.getId()))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "Restaurant not assigned to owner"));
    }

    public List<FoodItem> getMyFoods(Long ownerId) {

        Restaurant restaurant = getMyRestaurant(ownerId);

        return foodItemRepository.findAll()
                .stream()
                .filter(food ->
                        food.getRestaurant() != null
                        && food.getRestaurant().getId()
                                .equals(restaurant.getId()))
                .toList();
    }

    public FoodItem addFood(
            Long ownerId,
            FoodItem foodItem) {

        Restaurant restaurant = getMyRestaurant(ownerId);

        foodItem.setId(null);
        foodItem.setRestaurant(restaurant);
        foodItem.setAvailable(true);

        return foodItemRepository.save(foodItem);
    }

    public FoodItem updateFood(
            Long ownerId,
            Long foodId,
            FoodItem updatedFood) {

        Restaurant restaurant = getMyRestaurant(ownerId);

        FoodItem food = foodItemRepository.findById(foodId)
                .orElseThrow(() ->
                        new RuntimeException("Food item not found"));

        if (food.getRestaurant() == null
                || !food.getRestaurant().getId()
                        .equals(restaurant.getId())) {

            throw new RuntimeException(
                    "You cannot modify another restaurant's food");
        }

        food.setName(updatedFood.getName());
        food.setDescription(updatedFood.getDescription());
        food.setPrice(updatedFood.getPrice());
        food.setCategory(updatedFood.getCategory());
        food.setImageUrl(updatedFood.getImageUrl());

        return foodItemRepository.save(food);
    }

    public FoodItem updateFoodStatus(
            Long ownerId,
            Long foodId,
            Boolean available) {

        Restaurant restaurant = getMyRestaurant(ownerId);

        FoodItem food = foodItemRepository.findById(foodId)
                .orElseThrow(() ->
                        new RuntimeException("Food item not found"));

        if (food.getRestaurant() == null
                || !food.getRestaurant().getId()
                        .equals(restaurant.getId())) {

            throw new RuntimeException(
                    "You cannot modify another restaurant's food");
        }

        food.setAvailable(available);

        return foodItemRepository.save(food);
    }

    public List<Order> getMyOrders(Long ownerId) {

        Restaurant restaurant = getMyRestaurant(ownerId);

        return orderRepository.findAll()
                .stream()
                .filter(order ->
                        order.getItems()
                                .stream()
                                .anyMatch(item ->
                                        item.getFoodItem() != null
                                        && item.getFoodItem()
                                                .getRestaurant() != null
                                        && item.getFoodItem()
                                                .getRestaurant()
                                                .getId()
                                                .equals(restaurant.getId())))
                .toList();
}
    public Order updateOrderStatus(
            Long ownerId,
            Long orderId,
            String status) {

        Restaurant restaurant = getMyRestaurant(ownerId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        boolean belongsToRestaurant = order.getItems()
                .stream()
                .anyMatch(item ->
                        item.getFoodItem() != null
                        && item.getFoodItem().getRestaurant() != null
                        && item.getFoodItem().getRestaurant().getId()
                                .equals(restaurant.getId()));

        if (!belongsToRestaurant) {
            throw new RuntimeException(
                    "You cannot modify another restaurant's order");
        }

        order.setStatus(
                com.fooddelivery.entity.OrderStatus.valueOf(status)
        );

        return orderRepository.save(order);
    }
}
