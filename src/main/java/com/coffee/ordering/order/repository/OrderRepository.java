package com.coffee.ordering.order.repository;

import com.coffee.ordering.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByIdempotencyKey(String idempotencykey);
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);
}
