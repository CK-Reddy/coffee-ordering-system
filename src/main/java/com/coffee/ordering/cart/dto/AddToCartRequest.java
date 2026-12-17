package com.coffee.ordering.cart.dto;
import jakarta.validation.constraints.*;

import java.util.List;

public record AddToCartRequest(
    @NotNull Long menuItemId,
    List<Long> optionIds,
    @Min(1) int quantity) {

    public AddToCartRequest {
        if (optionIds == null) {
            optionIds = List.of();
        }
    }
}