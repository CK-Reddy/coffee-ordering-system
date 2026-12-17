package com.coffee.ordering.cart.repository;

import com.coffee.ordering.cart.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository  extends JpaRepository<Cart, Long> { }
