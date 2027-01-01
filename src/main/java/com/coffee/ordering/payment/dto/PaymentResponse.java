package com.coffee.ordering.payment.dto;

import com.coffee.ordering.payment.entity.PaymentStatus;

import java.math.BigDecimal;

public record PaymentResponse(
        Long paymentId,
        Long orderId,
        String clientSecret,
        BigDecimal amount,
        PaymentStatus status
) {
}
