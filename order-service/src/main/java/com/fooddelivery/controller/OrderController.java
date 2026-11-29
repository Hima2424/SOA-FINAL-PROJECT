package com.fooddelivery.controller;

import com.fooddelivery.dto.PlaceOrderRequest;
import com.fooddelivery.entity.Order;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.dto.PaymentRequest;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderController(
            OrderRepository orderRepository,
            OrderService orderService) {

        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @GetMapping
    public List<Order> getAllOrders() {

        return orderRepository.findAll();
    }

    @GetMapping("/{id}")
    public Order getOrder(
            @PathVariable Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
    }

    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUser(
            @PathVariable Long userId) {

        return orderRepository.findByUserId(userId);
    }

    @PostMapping("/place")
    public Order placeOrder(
            @RequestBody PlaceOrderRequest request) {

        return orderService.placeOrder(
                request.getUserId(),
                request.getDeliveryAddress());
    }
    @PostMapping("/{orderId}/pay")
    public Object makePayment(
            @PathVariable Long orderId,
            @RequestBody PaymentRequest request) {

        return orderService.makePayment(orderId, request);
    }
}