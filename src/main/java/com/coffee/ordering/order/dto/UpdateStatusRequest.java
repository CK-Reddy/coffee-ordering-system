package com.coffee.ordering.order.dto;

import com.coffee.ordering.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull OrderStatus status
        ) {
}
