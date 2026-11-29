package com.fooddelivery.controller;

import com.fooddelivery.entity.Payment;
import com.fooddelivery.entity.PaymentMethod;
import com.fooddelivery.service.PaymentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/order/{orderId}")
    public Payment makePayment(
            @PathVariable Long orderId,
            @RequestParam Double amount,
            @RequestParam PaymentMethod paymentMethod) {

        return paymentService.makePayment(
                orderId,
                amount,
                paymentMethod
        );
    }

    @GetMapping("/order/{orderId}")
    public Payment getPayment(@PathVariable Long orderId) {

        return paymentService.getPaymentByOrderId(orderId);
    }
}