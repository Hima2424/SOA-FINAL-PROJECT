
package com.fooddelivery.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.fooddelivery.entity.Cart;
import com.fooddelivery.entity.User;
import com.fooddelivery.service.CartService;

@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Add item to cart
    @PostMapping("/add")
    public ResponseEntity<Cart> addToCart(
            @AuthenticationPrincipal User user,
            @RequestParam Long foodItemId,
            @RequestParam int quantity) {

        return ResponseEntity.ok(
                cartService.addToCart(
                        user.getId(),
                        foodItemId,
                        quantity
                )
        );
    }

    // View my cart
    @GetMapping
    public ResponseEntity<List<Cart>> getCart(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                cartService.getCart(user.getId())
        );
    }

    // Update cart quantity
    @PutMapping("/update/{cartId}")
    public ResponseEntity<Cart> updateQuantity(
            @AuthenticationPrincipal User user,
            @PathVariable Long cartId,
            @RequestParam int quantity) {

        return ResponseEntity.ok(
                cartService.updateQuantity(
                        cartId,
                        quantity,
                        user.getId()
                )
        );
    }

    // Remove item from cart
    @DeleteMapping("/remove/{cartId}")
    public ResponseEntity<String> removeFromCart(
            @AuthenticationPrincipal User user,
            @PathVariable Long cartId) {

        cartService.removeFromCart(
                cartId,
                user.getId()
        );

        return ResponseEntity.ok(
                "Item removed from cart"
        );
    }

    // Clear my cart
    @DeleteMapping("/clear")
    public ResponseEntity<String> clearCart(
            @AuthenticationPrincipal User user) {

        cartService.clearCart(user.getId());

        return ResponseEntity.ok(
                "Cart cleared successfully"
        );
    }
}
