package com.coffee.ordering.order.service;

import com.coffee.ordering.cart.entity.Cart;
import com.coffee.ordering.cart.repository.CartRepository;
import com.coffee.ordering.common.PageResponse;
import com.coffee.ordering.common.ResourceNotFoundException;
import com.coffee.ordering.order.dto.OrderResponse;
import com.coffee.ordering.order.dto.PlaceOrderRequest;
import com.coffee.ordering.order.entity.Order;
import com.coffee.ordering.order.entity.OrderStatus;
import com.coffee.ordering.order.mapper.OrderMapper;
import com.coffee.ordering.order.repository.OrderRepository;
import com.coffee.ordering.payment.entity.Payment;
import com.coffee.ordering.payment.entity.PaymentStatus;
import com.coffee.ordering.payment.repository.PaymentRepository;
import com.coffee.ordering.user.entity.User;
import com.coffee.ordering.user.repository.UserRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.param.RefundCreateParams;
import org.springframework.data.domain.Page;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;

import org.springframework.security.access.AccessDeniedException;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final OrderMapper orderMapper;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public OrderService(OrderRepository  orderRepository, CartRepository cartRepository, OrderMapper orderMapper, UserRepository userRepository, PaymentRepository paymentRepository){
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.orderMapper = orderMapper;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    private Long currentUserId(){
        return (Long) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }

    private boolean currentUserIsStaff(){
        return SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a->a.getAuthority().equals("ROLE_BARISTA") || a.getAuthority().equals("ROLE_ADMIN"));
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
        User customer = userRepository.findById(currentUserId()).orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + currentUserId()));
        order.setCustomer(customer);
        Order saved = orderRepository.save(order);
        cartRepository.delete(cart);
        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId){
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found with id "+ orderId));
        if (!currentUserIsStaff() && (order.getCustomer() == null || !order.getCustomer().getId().equals(currentUserId()))){
            throw new ResourceNotFoundException("Order not found with id " + orderId);
        }
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus target){
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found " + orderId));

        if (!currentUserIsStaff()){
            if(order.getCustomer() == null || !order.getCustomer().getId().equals(currentUserId())){
                throw new ResourceNotFoundException("Order not found " + orderId);
            }
            if(target != OrderStatus.CANCELLED){
                throw new AccessDeniedException("Only staff can change order status");
            }
            if(order.getStatus() == OrderStatus.PREPARING){
                throw new AccessDeniedException("Order is already being prepared; only staff can cancel it now");
            }
        }

        assertTransitionAllowed(order.getStatus(), target);

        if(target == OrderStatus.READY){
            order.setPickupCode(String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        }
        if(order.getStatus() == OrderStatus.PAID && target == OrderStatus.CANCELLED ){
            Payment payment = paymentRepository.findByOrderIdAndStatus(order.getId(), PaymentStatus.SUCCEEDED)
                    .orElseThrow(()-> new IllegalStateException("Paid order has no successful payment"));
            try {
                RefundCreateParams params = RefundCreateParams.builder()
                        .setPaymentIntent(payment.getStripePaymentIntentId())
                        .build();
                Refund.create(params);
            } catch (StripeException e) {
                throw new IllegalStateException("Refund failed");
            }
            payment.setStatus(PaymentStatus.REFUNDED);
        }
        order.setStatus(target);
        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    private void assertTransitionAllowed(OrderStatus current, OrderStatus target){
        boolean allowed = switch(current){
            case PLACED -> target == OrderStatus.PAID || target == OrderStatus.CANCELLED;
            case PAID -> target == OrderStatus.PREPARING || target == OrderStatus.CANCELLED;
            case PREPARING -> target == OrderStatus.READY || target == OrderStatus.CANCELLED;
            case READY -> target == OrderStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;

        };
        if(!allowed){
            throw new IllegalStateException(
                    "Cannot change order status from " + current + " to " + target
            );
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getOrders(Pageable pageable){
        Page<Order> orders ;
        if(currentUserIsStaff()){
            orders = orderRepository.findAll(pageable);
        }
        else {
            orders = orderRepository.findByCustomerId(currentUserId(), pageable);
        }
        Page<OrderResponse> responses = orders.map(orderMapper::toResponse);
        return PageResponse.from(responses);
    }
}
