package com.fooddelivery.service;

import com.fooddelivery.entity.Cart;
import com.fooddelivery.entity.CartItem;
import com.fooddelivery.repository.CartItemRepository;
import com.fooddelivery.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    public Cart getOrCreateCart(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {

                    Cart cart = new Cart();
                    cart.setUserId(userId);

                    return cartRepository.save(cart);
                });
    }

    public CartItem addToCart(
            Long userId,
            Long foodItemId,
            Integer quantity,
            Double price) {

        Cart cart = getOrCreateCart(userId);

        CartItem item = cartItemRepository
                .findByCartIdAndFoodItemId(
                        cart.getId(),
                        foodItemId)
                .orElse(null);

        if (item != null) {

            item.setQuantity(
                    item.getQuantity() + quantity);

            return cartItemRepository.save(item);
        }

        CartItem newItem = new CartItem();

        newItem.setCartId(cart.getId());
        newItem.setFoodItemId(foodItemId);
        newItem.setQuantity(quantity);
        newItem.setPrice(price);

        return cartItemRepository.save(newItem);
    }

    public List<CartItem> getCartItems(Long userId) {

        Cart cart = getOrCreateCart(userId);

        return cartItemRepository.findByCartId(cart.getId());
    }

    public CartItem updateCartItem(
            Long userId,
            Long cartItemId,
            Integer quantity) {

        Cart cart = getOrCreateCart(userId);

        CartItem item = cartItemRepository
                .findById(cartItemId)
                .orElseThrow(() ->
                        new RuntimeException("Cart item not found"));

        if (!item.getCartId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to user");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return null;
        }

        item.setQuantity(quantity);

        return cartItemRepository.save(item);
    }

    public void removeFromCart(
            Long userId,
            Long cartItemId) {

        Cart cart = getOrCreateCart(userId);

        CartItem item = cartItemRepository
                .findById(cartItemId)
                .orElseThrow(() ->
                        new RuntimeException("Cart item not found"));

        if (!item.getCartId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to user");
        }

        cartItemRepository.delete(item);
    }

    public void clearCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        cartItemRepository.deleteByCartId(cart.getId());
    }
}