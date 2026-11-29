
package com.fooddelivery.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.User;
import com.fooddelivery.service.AdminService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // =========================
    // USERS
    // =========================

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {

        return ResponseEntity.ok(
                adminService.getAllUsers()
        );
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<User> updateUserStatus(
            @PathVariable Long id,
            @RequestParam Boolean active) {

        return ResponseEntity.ok(
                adminService.updateUserStatus(id, active)
        );
    }

    @PutMapping("/users/{id}/password")
    public ResponseEntity<String> resetUserPassword(
            @PathVariable Long id,
            @RequestParam String newPassword) {

        adminService.resetUserPassword(
                id,
                newPassword
        );

        return ResponseEntity.ok(
                "Password reset successfully"
        );
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long id) {

        adminService.deleteUser(id);

        return ResponseEntity.ok(
                "User deleted successfully"
        );
    }

    // =========================
    // FOODS
    // =========================

    @GetMapping("/foods")
    public ResponseEntity<List<FoodItem>> getAllFoods() {

        return ResponseEntity.ok(
                adminService.getAllFoods()
        );
    }

    @PutMapping("/foods/{id}/status")
    public ResponseEntity<FoodItem> updateFoodStatus(
            @PathVariable Long id,
            @RequestParam Boolean available) {

        return ResponseEntity.ok(
                adminService.updateFoodStatus(
                        id,
                        available
                )
        );
    }

    // =========================
    // RESTAURANTS
    // =========================

    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {

        return ResponseEntity.ok(
                adminService.getAllRestaurants()
        );
    }

    @PutMapping("/restaurants/{id}/status")
    public ResponseEntity<Restaurant> updateRestaurantStatus(
            @PathVariable Long id,
            @RequestParam Boolean active) {

        return ResponseEntity.ok(
                adminService.updateRestaurantStatus(
                        id,
                        active
                )
        );
    }

    @PutMapping("/restaurants/{restaurantId}/owner/{ownerId}")
    public ResponseEntity<Restaurant> assignRestaurantOwner(
            @PathVariable Long restaurantId,
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                adminService.assignRestaurantOwner(
                        restaurantId,
                        ownerId
                )
        );
    }

    // =========================
    // ORDERS
    // =========================

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {

        return ResponseEntity.ok(
                adminService.getAllOrders()
        );
    }

    // Assign delivery partner to an order
    @PutMapping(
            "/orders/{orderId}/delivery-partner/{deliveryPartnerId}"
    )
    public ResponseEntity<Order> assignDeliveryPartner(
            @PathVariable Long orderId,
            @PathVariable Long deliveryPartnerId) {

        return ResponseEntity.ok(
                adminService.assignDeliveryPartner(
                        orderId,
                        deliveryPartnerId
                )
        );
    }
}
