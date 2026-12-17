package com.coffee.ordering.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartLineResponse(
        Long lineId,
        Long menuItemId,
        String menuItemName,
        List<String> optionNames,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal) {}
