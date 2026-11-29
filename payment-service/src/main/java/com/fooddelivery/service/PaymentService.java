package com.fooddelivery.service;

import com.fooddelivery.entity.Payment;
import com.fooddelivery.entity.PaymentMethod;
import com.fooddelivery.entity.PaymentStatus;
import com.fooddelivery.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment makePayment(Long orderId,
                               Double amount,
                               PaymentMethod paymentMethod) {

        if (paymentRepository.existsByOrderId(orderId)) {
            throw new RuntimeException("Payment already exists for this order");
        }

        Payment payment = new Payment();

        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentDate(LocalDateTime.now());

        if (paymentMethod == PaymentMethod.COD) {
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("COD-" + UUID.randomUUID());
        } else {
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("TXN-" + UUID.randomUUID());
        }

        return paymentRepository.save(payment);
    }

    public Payment getPaymentByOrderId(Long orderId) {

        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found for order"));
    }
}