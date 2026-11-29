
package com.fooddelivery.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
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
public class AdminService {

    private final UserRepository userRepository;
    private final FoodItemRepository foodItemRepository;
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            FoodItemRepository foodItemRepository,
            OrderRepository orderRepository,
            RestaurantRepository restaurantRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.foodItemRepository = foodItemRepository;
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =====================================================
    // USERS
    // =====================================================

    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    public User updateUserStatus(
            Long id,
            Boolean active) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        user.setActive(active);

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        userRepository.delete(user);
    }

    public void resetUserPassword(
            Long id,
            String newPassword) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);
    }

    // =====================================================
    // FOODS
    // =====================================================

    public List<FoodItem> getAllFoods() {

        return foodItemRepository.findAll();
    }

    public FoodItem updateFoodStatus(
            Long id,
            Boolean available) {

        FoodItem foodItem =
                foodItemRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Food item not found"
                                ));

        foodItem.setAvailable(available);

        return foodItemRepository.save(foodItem);
    }

    // =====================================================
    // RESTAURANTS
    // =====================================================

    public List<Restaurant> getAllRestaurants() {

        return restaurantRepository.findAll();
    }

    public Restaurant updateRestaurantStatus(
            Long id,
            Boolean active) {

        Restaurant restaurant =
                restaurantRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Restaurant not found"
                                ));

        restaurant.setActive(active);

        return restaurantRepository.save(restaurant);
    }

    public Restaurant assignRestaurantOwner(
            Long restaurantId,
            Long ownerId) {

        Restaurant restaurant =
                restaurantRepository.findById(restaurantId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Restaurant not found"
                                ));

        User owner =
                userRepository.findById(ownerId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Owner not found"
                                ));

        if (owner.getRole()
                != Role.RESTAURANT_OWNER) {

            throw new RuntimeException(
                    "User is not a restaurant owner"
            );
        }

        if (!Boolean.TRUE.equals(
                owner.getActive())) {

            throw new RuntimeException(
                    "Restaurant owner is inactive"
            );
        }

        restaurant.setOwner(owner);

        return restaurantRepository.save(restaurant);
    }

    // =====================================================
    // ORDERS
    // =====================================================

    public List<Order> getAllOrders() {

        return orderRepository.findAll();
    }

    // =====================================================
    // ASSIGN DELIVERY PARTNER
    // =====================================================

    public Order assignDeliveryPartner(
            Long orderId,
            Long deliveryPartnerId) {

        // Find order
        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                ));

        // Find delivery partner
        User deliveryPartner =
                userRepository.findById(
                        deliveryPartnerId
                ).orElseThrow(() ->
                        new RuntimeException(
                                "Delivery partner not found"
                        ));

        // Check role
        if (deliveryPartner.getRole()
                != Role.DELIVERY_PARTNER) {

            throw new RuntimeException(
                    "User is not a delivery partner"
            );
        }

        // Check active status
        if (!Boolean.TRUE.equals(
                deliveryPartner.getActive())) {

            throw new RuntimeException(
                    "Delivery partner is inactive"
            );
        }

        // Assign delivery partner
        order.setDeliveryPartner(
                deliveryPartner
        );

        // Save order
        return orderRepository.save(order);
    }
}
