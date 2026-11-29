package com.fooddelivery.service;

import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.repository.FoodItemRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodItemService {

    private final FoodItemRepository foodItemRepository;

    public FoodItemService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    // CREATE
    public FoodItem createFood(FoodItem foodItem) {
        return foodItemRepository.save(foodItem);
    }

    // GET ALL
    public List<FoodItem> getAllFoods() {
        return foodItemRepository.findAll();
    }

    // GET BY RESTAURANT
    public List<FoodItem> getFoodsByRestaurant(Long restaurantId) {
        return foodItemRepository.findByRestaurantId(restaurantId);
    }

    // GET BY ID
    public FoodItem getFoodById(Long id) {
        return foodItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food item not found"));
    }

    // UPDATE
    public FoodItem updateFood(Long id, FoodItem foodItem) {

        FoodItem existingFood = foodItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food item not found"));

        existingFood.setName(foodItem.getName());
        existingFood.setDescription(foodItem.getDescription());
        existingFood.setPrice(foodItem.getPrice());
        existingFood.setCategory(foodItem.getCategory());
        existingFood.setAvailable(foodItem.getAvailable());
        existingFood.setImageUrl(foodItem.getImageUrl());

        return foodItemRepository.save(existingFood);
    }

    // DELETE
    public void deleteFood(Long id) {
        if (!foodItemRepository.existsById(id)) {
            throw new RuntimeException("Food item not found");
        }

        foodItemRepository.deleteById(id);
    }
}