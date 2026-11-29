
package com.fooddelivery.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.User;
import com.fooddelivery.service.DeliveryPartnerService;

@RestController
@RequestMapping("/api/delivery")
@CrossOrigin(origins = "*")
public class DeliveryPartnerController {

    private final DeliveryPartnerService deliveryPartnerService;

    public DeliveryPartnerController(
            DeliveryPartnerService deliveryPartnerService) {

        this.deliveryPartnerService =
                deliveryPartnerService;
    }

    // =====================================================
    // GET MY ASSIGNED ORDERS
    // =====================================================

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getMyOrders(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                deliveryPartnerService.getMyOrders(
                        user.getId()
                )
        );
    }

    // =====================================================
    // UPDATE DELIVERY STATUS
    // =====================================================

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<Order> updateDeliveryStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                deliveryPartnerService
                        .updateDeliveryStatus(
                                user.getId(),
                                orderId,
                                status
                        )
        );
    }
}