package com.coffee.ordering.cart.mapper;

import com.coffee.ordering.cart.dto.CartLineResponse;
import com.coffee.ordering.cart.dto.CartResponse;
import com.coffee.ordering.cart.entity.Cart;
import com.coffee.ordering.cart.entity.CartLine;
import com.coffee.ordering.menu.entity.ItemOption;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class CartMapper {

    public CartResponse toResponse(Cart cart) {
        List<CartLineResponse> lineResponses = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for(CartLine line : cart.getLines()) {
            CartLineResponse lineResponse = toLineResponse(line);
            lineResponses.add(lineResponse);
            total = total.add(lineResponse.lineTotal());
        }

        return new CartResponse(cart.getId(), lineResponses, total);

    }

    private CartLineResponse toLineResponse(CartLine line){
       BigDecimal unitPrice = line.getMenuItem().getBasePrice();
       List<String> optionNames = new ArrayList<>();

       for(ItemOption option : line.getOptions()) {
           unitPrice = unitPrice.add(option.getPriceDelta());
           optionNames.add(option.getName());
       }

       BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(line.getQuantity()));

       return new CartLineResponse(
               line.getId(),
               line.getMenuItem().getId(),
               line.getMenuItem().getName(),
               optionNames,
               unitPrice,
               line.getQuantity(),
               lineTotal
       );
    }
}
