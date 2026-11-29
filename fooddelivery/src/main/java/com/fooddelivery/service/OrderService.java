
package com.fooddelivery.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fooddelivery.entity.Cart;
import com.fooddelivery.entity.FoodItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderItem;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.CartRepository;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // PLACE ORDER
    // =========================================================

    @Transactional
    public Order placeOrder(
            Long userId,
            String deliveryAddress) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<Cart> cartItems =
                cartRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();

        order.setUser(user);
        order.setStatus(OrderStatus.PLACED);
        order.setDeliveryAddress(deliveryAddress);

        double totalAmount = 0.0;

        List<OrderItem> orderItems =
                new ArrayList<>();

        for (Cart cart : cartItems) {

            FoodItem foodItem =
                    cart.getFoodItem();

            // Check food availability
            if (!Boolean.TRUE.equals(
                    foodItem.getAvailable())) {

                throw new RuntimeException(
                        "Food item is currently unavailable: "
                                + foodItem.getName()
                );
            }

            // Check restaurant availability
            if (foodItem.getRestaurant() == null
                    || !Boolean.TRUE.equals(
                            foodItem.getRestaurant().getActive())) {

                throw new RuntimeException(
                        "Restaurant is currently inactive"
                );
            }

            OrderItem orderItem =
                    new OrderItem();

            orderItem.setOrder(order);
            orderItem.setFoodItem(foodItem);
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setPrice(foodItem.getPrice());

            totalAmount +=
                    foodItem.getPrice()
                            * cart.getQuantity();

            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        order.setItems(orderItems);

        Order savedOrder =
                orderRepository.save(order);

        cartRepository.deleteByUser(user);

        return savedOrder;
    }

    // =========================================================
    // GET ALL ORDERS
    // ADMIN USE
    // =========================================================

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // =========================================================
    // GET ORDER BY ID
    // =========================================================

    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found"));
    }

    // =========================================================
    // GET USER ORDERS
    // =========================================================

    public List<Order> getOrdersByUser(
            Long userId) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"));

        return orderRepository.findByUser(user);
    }

    // =========================================================
    // GET ORDER BY ID FOR CUSTOMER
    // =========================================================

    public Order getCustomerOrder(
            Long orderId,
            Long userId) {

        Order order =
                getOrderById(orderId);

        if (!order.getUser().getId().equals(userId)) {

            throw new RuntimeException(
                    "You cannot access another user's order");
        }

        return order;
    }

    // =========================================================
    // CANCEL CUSTOMER ORDER
    // =========================================================

    public Order cancelCustomerOrder(
            Long orderId,
            Long userId) {

        Order order =
                getCustomerOrder(orderId, userId);

        if (order.getStatus() == OrderStatus.CANCELLED) {

            throw new RuntimeException(
                    "Order is already cancelled");
        }

        order.setStatus(
                OrderStatus.CANCELLED
        );

        return orderRepository.save(order);
    }

    // =========================================================
    // UPDATE ORDER STATUS
    // ADMIN / OWNER USE
    // =========================================================

    public Order updateOrderStatus(
            Long id,
            OrderStatus status) {

        Order order =
                getOrderById(id);

        order.setStatus(status);

        return orderRepository.save(order);
    }

    // =========================================================
    // CANCEL ORDER
    // ADMIN USE
    // =========================================================

    public Order cancelOrder(Long id) {

        Order order =
                getOrderById(id);

        order.setStatus(
                OrderStatus.CANCELLED
        );

        return orderRepository.save(order);
    }

    // =========================================================
    // DELETE ORDER
    // ADMIN USE
    // =========================================================

    public void deleteOrder(Long id) {

        if (!orderRepository.existsById(id)) {

            throw new RuntimeException(
                    "Order not found");
        }

        orderRepository.deleteById(id);
    }
}
