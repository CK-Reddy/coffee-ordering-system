package com.coffee.ordering.order.service;

import com.coffee.ordering.cart.entity.Cart;
import com.coffee.ordering.cart.repository.CartRepository;
import com.coffee.ordering.common.ResourceNotFoundException;
import com.coffee.ordering.order.dto.OrderResponse;
import com.coffee.ordering.order.dto.PlaceOrderRequest;
import com.coffee.ordering.order.entity.Order;
import com.coffee.ordering.order.mapper.OrderMapper;
import com.coffee.ordering.order.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository  orderRepository, CartRepository cartRepository, OrderMapper orderMapper){
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request){
        Optional<Order> existing = orderRepository.findByIdempotencyKey(request.idempotencyKey());
        if(existing.isPresent()){
            return orderMapper.toResponse((existing.get()));
        }

        Cart cart = cartRepository.findById(request.cartId())
                .orElseThrow(()-> new ResourceNotFoundException("Cart not found with id" + request.cartId()));

        if(cart.getLines().isEmpty()){
            throw new IllegalArgumentException("Cannot place an order for an empty cart");
        }

        Order order = orderMapper.toOrder(cart, request.idempotencyKey());
        Order saved = orderRepository.save(order);
        cartRepository.delete(cart);
        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId){
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found with id "+ orderId));
        return orderMapper.toResponse(order);
    }
}
