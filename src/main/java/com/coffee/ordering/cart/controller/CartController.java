package com.coffee.ordering.cart.controller;

import com.coffee.ordering.cart.dto.AddToCartRequest;
import com.coffee.ordering.cart.dto.CartResponse;
import com.coffee.ordering.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping()
    public ResponseEntity<CartResponse> createCart(){
        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.createCart());
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable Long cartId) {
        return ResponseEntity.ok(cartService.getCart(cartId));
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartResponse> addItem(@PathVariable Long cartId,  @Valid
    @RequestBody AddToCartRequest request ){
        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.addItem(cartId, request));
    }

    @DeleteMapping("/{cartId}/items/{lineId}")
    public ResponseEntity<CartResponse> removeLine(@PathVariable Long cartId, @PathVariable Long lineId){
        return ResponseEntity.ok(cartService.removeLine(cartId, lineId));
    }

}
