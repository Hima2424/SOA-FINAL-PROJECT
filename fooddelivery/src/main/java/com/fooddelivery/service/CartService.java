
package com.fooddelivery.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fooddelivery.entity.Cart;
import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.CartRepository;
import com.fooddelivery.repository.FoodItemRepository;
import com.fooddelivery.repository.UserRepository;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final FoodItemRepository foodItemRepository;

    public CartService(
            CartRepository cartRepository,
            UserRepository userRepository,
            FoodItemRepository foodItemRepository) {

        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.foodItemRepository = foodItemRepository;
    }

    // Add food item to cart
    public Cart addToCart(
            Long userId,
            Long foodItemId,
            int quantity) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        FoodItem foodItem =
                foodItemRepository.findById(foodItemId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Food item not found"));

        if (quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than 0");
        }

        Cart cart = cartRepository
                .findByUserAndFoodItem(user, foodItem)
                .orElse(null);

        if (cart != null) {
            cart.setQuantity(
                    cart.getQuantity() + quantity
            );
        } else {
            cart = new Cart(
                    user,
                    foodItem,
                    quantity
            );
        }

        return cartRepository.save(cart);
    }

    // View user's cart
    public List<Cart> getCart(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return cartRepository.findByUser(user);
    }

    // Update cart quantity
    public Cart updateQuantity(
            Long cartId,
            int quantity,
            Long userId) {

        if (quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than 0");
        }

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart item not found"));

        if (!cart.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "You cannot modify another user's cart");
        }

        cart.setQuantity(quantity);

        return cartRepository.save(cart);
    }

    // Remove one item from cart
    public void removeFromCart(
            Long cartId,
            Long userId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart item not found"));

        if (!cart.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "You cannot modify another user's cart");
        }

        cartRepository.delete(cart);
    }

    // Clear user's cart
    @Transactional
    public void clearCart(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        cartRepository.deleteByUser(user);
    }
}
