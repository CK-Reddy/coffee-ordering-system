package com.coffee.ordering.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(
        @NotNull Long cartId,
        @NotBlank String idempotencyKey) {}
