package com.coffee.ordering.payment.controller;

import com.coffee.ordering.payment.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.stripe.model.Event;

@RestController
@RequestMapping("/api/payments")
public class StripeWebhookController {

    private final PaymentService paymentService;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    public StripeWebhookController(PaymentService paymentService){
        this.paymentService = paymentService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String signature){

        Event event;
        try{
            event = Webhook.constructEvent(payload, signature, webhookSecret);
        } catch (SignatureVerificationException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if("payment_intent.succeeded".equals(event.getType())){
            PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer()
                    .getObject().orElse(null);
            if(intent != null){
                paymentService.handlePaymentSucceeded(intent.getId());
            }
        }
        if("payment_intent.payment_failed".equals(event.getType())){
            PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer()
                    .getObject().orElse(null);
            if(intent != null) {
                paymentService.handlePaymentFailed(intent.getId());
            }
        }
        return ResponseEntity.ok().build();
    }
}
