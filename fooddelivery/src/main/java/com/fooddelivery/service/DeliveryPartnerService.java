
package com.fooddelivery.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.entity.Role;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.UserRepository;

@Service
public class DeliveryPartnerService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public DeliveryPartnerService(
            UserRepository userRepository,
            OrderRepository orderRepository) {

        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public User getDeliveryPartner(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Delivery partner not found"));

        if (user.getRole() != Role.DELIVERY_PARTNER) {
            throw new RuntimeException(
                    "User is not a delivery partner");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException(
                    "Delivery partner is inactive");
        }

        return user;
    }

    public List<Order> getMyOrders(Long userId) {

        User deliveryPartner =
                getDeliveryPartner(userId);

        return orderRepository.findAll()
                .stream()
                .filter(order ->
                        order.getDeliveryPartner() != null
                        && order.getDeliveryPartner()
                                .getId()
                                .equals(deliveryPartner.getId())
                )
                .toList();
    }

    public Order updateDeliveryStatus(
            Long userId,
            Long orderId,
            String status) {

        User deliveryPartner =
                getDeliveryPartner(userId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found"));

        if (order.getDeliveryPartner() == null
                || !order.getDeliveryPartner()
                        .getId()
                        .equals(deliveryPartner.getId())) {

            throw new RuntimeException(
                    "This order is not assigned to you");
        }

        String newStatus = status.toUpperCase();

        OrderStatus currentStatus = order.getStatus();

        if (newStatus.equals("OUT_FOR_DELIVERY")) {

            if (currentStatus != OrderStatus.PREPARING) {
                throw new RuntimeException(
                        "Order must be PREPARING before going OUT_FOR_DELIVERY");
            }

            order.setStatus(
                    OrderStatus.OUT_FOR_DELIVERY
            );

        } else if (newStatus.equals("DELIVERED")) {

            if (currentStatus != OrderStatus.OUT_FOR_DELIVERY) {
                throw new RuntimeException(
                        "Order must be OUT_FOR_DELIVERY before DELIVERED");
            }

            order.setStatus(
                    OrderStatus.DELIVERED
            );

        } else {

            throw new RuntimeException(
                    "Invalid delivery status");
        }

        return orderRepository.save(order);
    }
}