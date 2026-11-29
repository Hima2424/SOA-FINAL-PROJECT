package com.fooddelivery.controller;

import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.service.FoodItemService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@CrossOrigin(origins = "http://localhost:5173")
public class FoodItemController {

    private final FoodItemService foodItemService;

    public FoodItemController(FoodItemService foodItemService) {
        this.foodItemService = foodItemService;
    }

    // CREATE FOOD
    @PostMapping
    public ResponseEntity<FoodItem> createFood(
            @RequestBody FoodItem foodItem) {

        return ResponseEntity.ok(
                foodItemService.createFood(foodItem)
        );
    }

    // GET ALL FOODS
    @GetMapping
    public ResponseEntity<List<FoodItem>> getAllFoods() {

        return ResponseEntity.ok(
                foodItemService.getAllFoods()
        );
    }

    // GET FOODS BY RESTAURANT
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<FoodItem>> getFoodsByRestaurant(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(
                foodItemService.getFoodsByRestaurant(restaurantId)
        );
    }

    // GET FOOD BY ID
    @GetMapping("/{id}")
    public ResponseEntity<FoodItem> getFoodById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                foodItemService.getFoodById(id)
        );
    }

    // UPDATE FOOD
    @PutMapping("/{id}")
    public ResponseEntity<FoodItem> updateFood(
            @PathVariable Long id,
            @RequestBody FoodItem foodItem) {

        return ResponseEntity.ok(
                foodItemService.updateFood(id, foodItem)
        );
    }

    // DELETE FOOD
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFood(
            @PathVariable Long id) {

        foodItemService.deleteFood(id);

        return ResponseEntity.ok(
                "Food item deleted successfully"
        );
    }
}