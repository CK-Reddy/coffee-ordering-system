package com.coffee.ordering.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderItemResponse(
        Long itemId,
        Long menuItemId,
        String itemName,
        List<String> optionNames,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
}
