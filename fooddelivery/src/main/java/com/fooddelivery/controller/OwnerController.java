
package com.fooddelivery.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.User;
import com.fooddelivery.service.OwnerService;

@RestController
@RequestMapping("/api/owner")
@CrossOrigin(origins = "*")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    // GET MY RESTAURANT
    @GetMapping("/restaurant")
    public ResponseEntity<Restaurant> getMyRestaurant(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                ownerService.getMyRestaurant(user.getId())
        );
    }

    // GET MY FOODS
    @GetMapping("/foods")
    public ResponseEntity<List<FoodItem>> getMyFoods(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                ownerService.getMyFoods(user.getId())
        );
    }

    // ADD FOOD
    @PostMapping("/foods")
    public ResponseEntity<FoodItem> addFood(
            @AuthenticationPrincipal User user,
            @RequestBody FoodItem foodItem) {

        return ResponseEntity.ok(
                ownerService.addFood(
                        user.getId(),
                        foodItem
                )
        );
    }

    // UPDATE FOOD
    @PutMapping("/foods/{foodId}")
    public ResponseEntity<FoodItem> updateFood(
            @AuthenticationPrincipal User user,
            @PathVariable Long foodId,
            @RequestBody FoodItem foodItem) {

        return ResponseEntity.ok(
                ownerService.updateFood(
                        user.getId(),
                        foodId,
                        foodItem
                )
        );
    }

    // UPDATE FOOD AVAILABILITY
    @PutMapping("/foods/{foodId}/status")
    public ResponseEntity<FoodItem> updateFoodStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Long foodId,
            @RequestParam Boolean available) {

        return ResponseEntity.ok(
                ownerService.updateFoodStatus(
                        user.getId(),
                        foodId,
                        available
                )
        );
    }

    // GET MY ORDERS
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getMyOrders(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                ownerService.getMyOrders(user.getId())
        );
    }

    // UPDATE MY ORDER STATUS
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                ownerService.updateOrderStatus(
                        user.getId(),
                        orderId,
                        status
                )
        );
    }
}
