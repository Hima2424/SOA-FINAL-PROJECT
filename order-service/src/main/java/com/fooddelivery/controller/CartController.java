package com.fooddelivery.controller;

import com.fooddelivery.entity.CartItem;
import com.fooddelivery.service.CartService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public CartItem addToCart(
            @RequestParam Long userId,
            @RequestParam Long foodItemId,
            @RequestParam Integer quantity,
            @RequestParam Double price) {

        return cartService.addToCart(
                userId,
                foodItemId,
                quantity,
                price);
    }

    @GetMapping
    public List<CartItem> getCart(
            @RequestParam Long userId) {

        return cartService.getCartItems(userId);
    }

    @PutMapping("/update/{cartItemId}")
    public CartItem updateCart(
            @PathVariable Long cartItemId,
            @RequestParam Long userId,
            @RequestParam Integer quantity) {

        return cartService.updateCartItem(
                userId,
                cartItemId,
                quantity);
    }

    @DeleteMapping("/remove/{cartItemId}")
    public String removeFromCart(
            @PathVariable Long cartItemId,
            @RequestParam Long userId) {

        cartService.removeFromCart(
                userId,
                cartItemId);

        return "Item removed from cart";
    }

    @DeleteMapping("/clear")
    public String clearCart(
            @RequestParam Long userId) {

        cartService.clearCart(userId);

        return "Cart cleared";
    }
}