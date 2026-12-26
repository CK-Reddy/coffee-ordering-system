package com.coffee.ordering.order.dto;

import com.coffee.ordering.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        OrderStatus status,
        List<OrderItemResponse> items,
        BigDecimal total,
        String pickupCode,
        LocalDateTime createdAt
) {
}
