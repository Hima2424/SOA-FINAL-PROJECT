
package com.fooddelivery.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.Payment;
import com.fooddelivery.entity.PaymentMethod;
import com.fooddelivery.entity.PaymentStatus;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // =====================================================
    // CREATE PAYMENT
    // =====================================================

    public Payment createPayment(
            Long userId,
            Long orderId,
            PaymentMethod paymentMethod) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                ));

        // Check order belongs to logged-in customer
        if (order.getUser() == null
                || !order.getUser()
                        .getId()
                        .equals(userId)) {

            throw new RuntimeException(
                    "You are not authorized to pay for this order"
            );
        }

        // Prevent duplicate payment
        if (paymentRepository
                .findByOrderId(orderId)
                .isPresent()) {

            throw new RuntimeException(
                    "Payment already exists for this order"
            );
        }

        Payment payment = new Payment();

        payment.setAmount(
                order.getTotalAmount()
        );

        payment.setPaymentMethod(
                paymentMethod
        );

        payment.setPaymentDate(
                LocalDateTime.now()
        );

        // COD is immediately considered successful
        if (paymentMethod == PaymentMethod.COD) {

            payment.setPaymentStatus(
                    PaymentStatus.SUCCESS
            );

            payment.setTransactionId(
                    "COD-" + UUID.randomUUID()
            );

        } else {

            // Simulated online payment
            payment.setPaymentStatus(
                    PaymentStatus.SUCCESS
            );

            payment.setTransactionId(
                    "TXN-" + UUID.randomUUID()
            );
        }

        payment.setOrder(order);

        return paymentRepository.save(payment);
    }

    // =====================================================
    // GET PAYMENT
    // =====================================================

    public Payment getPayment(
            Long userId,
            Long orderId) {

        Payment payment =
                paymentRepository
                        .findByOrderId(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Payment not found"
                                ));

        if (payment.getOrder() == null
                || payment.getOrder().getUser() == null
                || !payment.getOrder()
                        .getUser()
                        .getId()
                        .equals(userId)) {

            throw new RuntimeException(
                    "You are not authorized to view this payment"
            );
        }

        return payment;
    }
}
