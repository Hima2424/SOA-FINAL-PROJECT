
package com.fooddelivery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.fooddelivery.entity.Payment;
import com.fooddelivery.entity.PaymentMethod;
import com.fooddelivery.entity.User;
import com.fooddelivery.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    // =====================================================
    // CREATE PAYMENT
    // =====================================================

    @PostMapping("/order/{orderId}")
    public ResponseEntity<Payment> createPayment(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId,
            @RequestParam PaymentMethod paymentMethod) {

        return ResponseEntity.ok(
                paymentService.createPayment(
                        user.getId(),
                        orderId,
                        paymentMethod
                )
        );
    }

    // =====================================================
    // GET PAYMENT
    // =====================================================

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPayment(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.getPayment(
                        user.getId(),
                        orderId
                )
        );
    }
}