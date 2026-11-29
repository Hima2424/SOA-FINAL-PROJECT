
package com.fooddelivery.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.entity.User;
import com.fooddelivery.service.OrderService;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // =========================================================
    // CUSTOMER - PLACE ORDER
    // =========================================================

    @PostMapping("/place")
    public ResponseEntity<Order> placeOrder(
            @AuthenticationPrincipal User user,
            @RequestParam String deliveryAddress) {

        return ResponseEntity.ok(
                orderService.placeOrder(
                        user.getId(),
                        deliveryAddress
                )
        );
    }

    // =========================================================
    // ADMIN - GET ALL ORDERS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {

        return ResponseEntity.ok(
                orderService.getAllOrders()
        );
    }

    // =========================================================
    // CUSTOMER - GET MY ORDERS
    // =========================================================

    @GetMapping("/my-orders")
    public ResponseEntity<List<Order>> getMyOrders(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                orderService.getOrdersByUser(
                        user.getId()
                )
        );
    }

    // =========================================================
    // CUSTOMER - GET MY ORDER BY ID
    // =========================================================

    @GetMapping("/my-orders/{id}")
    public ResponseEntity<Order> getMyOrderById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderService.getCustomerOrder(
                        id,
                        user.getId()
                )
        );
    }

    // =========================================================
    // CUSTOMER - CANCEL MY ORDER
    // =========================================================

    @PutMapping("/my-orders/{id}/cancel")
    public ResponseEntity<Order> cancelMyOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderService.cancelCustomerOrder(
                        id,
                        user.getId()
                )
        );
    }

    // =========================================================
    // ADMIN / OWNER - GET ORDER BY ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderService.getOrderById(id)
        );
    }

    // =========================================================
    // ADMIN / OWNER - UPDATE ORDER STATUS
    // =========================================================

    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(
                        id,
                        status
                )
        );
    }

    // =========================================================
    // ADMIN - CANCEL ORDER
    // =========================================================

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderService.cancelOrder(id)
        );
    }

    // =========================================================
    // ADMIN - DELETE ORDER
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrder(
            @PathVariable Long id) {

        orderService.deleteOrder(id);

        return ResponseEntity.ok(
                "Order deleted successfully"
        );
    }
}