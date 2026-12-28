package com.coffee.ordering.order.controller;

import com.coffee.ordering.common.PageResponse;
import com.coffee.ordering.order.dto.OrderResponse;
import com.coffee.ordering.order.dto.PlaceOrderRequest;
import com.coffee.ordering.order.dto.UpdateStatusRequest;
import com.coffee.ordering.order.entity.OrderStatus;
import com.coffee.ordering.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableArgumentResolver;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    @PostMapping()
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id){
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @PatchMapping("/{id}/status")
        public ResponseEntity<OrderResponse> updateStatusRequest(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request){
            return ResponseEntity.ok(orderService.updateStatus(id, request.status()));
        }

    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>>getOrders(
            @PageableDefault(size=10,sort="createdAt",direction= Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrders(pageable));
    }
}
