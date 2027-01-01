package com.coffee.ordering.payment.controller;

import com.coffee.ordering.payment.dto.PaymentResponse;
import com.coffee.ordering.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{orderId}/payment")
    public ResponseEntity<PaymentResponse> createPayment(@PathVariable Long orderId){
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPayment(orderId));
    }
}
