package com.coffee.ordering.payment.service;

import com.coffee.ordering.common.ResourceNotFoundException;
import com.coffee.ordering.order.entity.Order;
import com.coffee.ordering.order.entity.OrderStatus;
import com.coffee.ordering.order.repository.OrderRepository;
import com.coffee.ordering.payment.dto.PaymentResponse;
import com.coffee.ordering.payment.entity.Payment;
import com.coffee.ordering.payment.entity.PaymentStatus;
import com.coffee.ordering.payment.repository.PaymentRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    private Long currentUserId(){
        return (Long) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }

    @Transactional
    public PaymentResponse createPayment(Long orderId){
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found with id " + orderId ));

        if(order.getCustomer() == null || !order.getCustomer().getId().equals(currentUserId())){
            throw new ResourceNotFoundException("Order not found with id " + orderId);
        }

        if(order.getStatus() != OrderStatus.PLACED){
            throw new IllegalStateException("Order is not awaiting payment");
        }
        if(paymentRepository.findByOrderIdAndStatus(orderId, PaymentStatus.SUCCEEDED).isPresent()){
            throw new IllegalStateException("Order is already paid");
        }
        var pending = paymentRepository.findByOrderIdAndStatus(orderId,  PaymentStatus.PENDING);
        if(pending.isPresent()){
            Payment existing = pending.get();
            try {
                PaymentIntent intent = PaymentIntent.retrieve(existing.getStripePaymentIntentId());
                return new PaymentResponse(existing.getId(), orderId, intent.getClientSecret(), existing.getAmount(), existing.getStatus());
            } catch (StripeException e){
                throw new IllegalStateException("Could not reach Stripe");
            }
        }
        long amountInCents = order.getTotal().movePointRight(2).longValueExact();

        PaymentIntent intent;
        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInCents)
                    .setCurrency("usd")
                    .putMetadata("order_id", orderId.toString())
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .setAllowRedirects(PaymentIntentCreateParams.AutomaticPaymentMethods.AllowRedirects.NEVER).build())
                    .build();
             intent = PaymentIntent.create(params);
        } catch (StripeException e){
            throw new IllegalStateException("Could not reach Stripe");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setStripePaymentIntentId(intent.getId());
        payment.setAmount(order.getTotal());
        payment.setCurrency("usd");
        payment.setStatus(PaymentStatus.PENDING);
        Payment saved = paymentRepository.save(payment);

        return new PaymentResponse(saved.getId(), orderId, intent.getClientSecret(), saved.getAmount(), saved.getStatus());
    }

    @Transactional
    public void handlePaymentSucceeded(String paymentIntentId){
        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(()-> new ResourceNotFoundException("Payment not found for intent " + paymentIntentId));

        if(payment.getStatus() == PaymentStatus.SUCCEEDED) {
            return;
        }
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.getOrder().setStatus(OrderStatus.PAID);
    }

    @Transactional
    public void handlePaymentFailed(String paymentIntentId){
        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(()-> new ResourceNotFoundException("Payment not found for intent " + paymentIntentId));

        if(payment.getStatus() == PaymentStatus.FAILED){
            return;
        }
        payment.setStatus(PaymentStatus.FAILED);
    }
}
