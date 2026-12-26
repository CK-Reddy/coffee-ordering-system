package com.coffee.ordering.order.mapper;

import com.coffee.ordering.cart.entity.Cart;
import com.coffee.ordering.cart.entity.CartLine;
import com.coffee.ordering.menu.entity.ItemOption;
import com.coffee.ordering.menu.entity.MenuItem;
import com.coffee.ordering.order.dto.OrderItemResponse;
import com.coffee.ordering.order.dto.OrderResponse;
import com.coffee.ordering.order.entity.Order;
import com.coffee.ordering.order.entity.OrderItem;
import com.coffee.ordering.order.entity.OrderStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class OrderMapper {
    public Order toOrder(Cart cart, String idempotencyKey){
       Order order = new Order();
       order.setStatus(OrderStatus.PLACED);
       order.setIdempotencyKey(idempotencyKey);

        BigDecimal total = BigDecimal.ZERO;
        for(CartLine line : cart.getLines()){
            OrderItem item = toOrderItem(line);
            item.setOrder(order);
            order.getItems().add(item);
            total = total.add(item.getLineTotal());
        }
        order.setTotal(total);
        return order;
    }

    private OrderItem toOrderItem(CartLine line){
        MenuItem menuItem = line.getMenuItem();

        BigDecimal unitPrice = menuItem.getBasePrice();
        List<String> optionNames = new ArrayList<>();
        for(ItemOption option: line.getOptions()){
            unitPrice = unitPrice.add(option.getPriceDelta());
            optionNames.add(option.getName());
        }

        OrderItem item = new OrderItem();
        item.setMenuItemId(menuItem.getId());
        item.setItemName(menuItem.getName());
        item.setOptionNames(optionNames);
        item.setUnitPrice(unitPrice);
        item.setQuantity(line.getQuantity());
        item.setLineTotal(unitPrice.multiply(BigDecimal.valueOf(line.getQuantity())));
        return item;
    }

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = new ArrayList<>();
        for(OrderItem item : order.getItems()){
            items.add(toItemResponse(item));
        }
        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                items,
                order.getTotal(),
                order.getPickupCode(),
                order.getCreatedAt()
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item){
        return new OrderItemResponse(
                item.getId(),
                item.getMenuItemId(),
                item.getItemName(),
                new ArrayList<>(item.getOptionNames()),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getLineTotal()
        );
    }

}
