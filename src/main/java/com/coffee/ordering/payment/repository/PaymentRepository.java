package com.coffee.ordering.payment.repository;

import com.coffee.ordering.payment.entity.Payment;
import com.coffee.ordering.payment.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByStripePaymentIntentId(String stripePaymentIntentId);
    Optional<Payment> findByOrderIdAndStatus(Long orderId, PaymentStatus status);
}
