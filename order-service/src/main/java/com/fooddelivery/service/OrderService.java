package com.fooddelivery.service;

import com.fooddelivery.dto.PaymentRequest;
import com.fooddelivery.entity.Cart;
import com.fooddelivery.entity.CartItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.repository.CartItemRepository;
import com.fooddelivery.repository.CartRepository;
import com.fooddelivery.repository.OrderRepository;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final RestClient.Builder restClientBuilder;
    private final DiscoveryClient discoveryClient;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            RestClient.Builder restClientBuilder,
            DiscoveryClient discoveryClient) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.restClientBuilder = restClientBuilder;
        this.discoveryClient = discoveryClient;
    }

    // ==============================
    // PLACE ORDER
    // ==============================

    @Transactional
    public Order placeOrder(Long userId, String deliveryAddress) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        List<CartItem> items =
                cartItemRepository.findByCartId(cart.getId());

        if (items.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double totalAmount = 0.0;

        for (CartItem item : items) {
            totalAmount +=
                    item.getPrice() * item.getQuantity();
        }

        Order order = new Order();

        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setDeliveryAddress(deliveryAddress);
        order.setStatus(OrderStatus.PLACED);

        Order savedOrder =
                orderRepository.save(order);

        cartItemRepository.deleteByCartId(cart.getId());

        return savedOrder;
    }

    // ==============================
    // ORDER → PAYMENT SERVICE
    // ==============================

    public Object makePayment(
            Long orderId,
            PaymentRequest request) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getTotalAmount() == null) {
            throw new RuntimeException(
                    "Order amount not available");
        }

        request.setAmount(order.getTotalAmount());

        // Find PAYMENT-SERVICE through Eureka
        List<ServiceInstance> instances =
                discoveryClient.getInstances("PAYMENT-SERVICE");

        if (instances.isEmpty()) {
            throw new RuntimeException(
                    "PAYMENT-SERVICE is not available in Eureka");
        }

        ServiceInstance paymentService =
                instances.get(0);

        String paymentUrl =
                paymentService.getUri().toString()
                + "/api/payments/order/"
                + orderId
                + "?amount="
                + request.getAmount()
                + "&paymentMethod="
                + request.getPaymentMethod();

        return restClientBuilder
                .build()
                .post()
                .uri(paymentUrl)
                .retrieve()
                .body(Object.class);
    }
}