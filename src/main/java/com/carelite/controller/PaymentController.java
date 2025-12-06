package com.carelite.controller;

import com.carelite.entity.OrderEntity;
import com.carelite.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Razorpay integration (server-side) - simplified example.
 * Replace key/secret usage with secure vault in production.
 */
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderRepository orderRepository;

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(String.valueOf(body.get("orderId")));
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();
        // In real flow, call Razorpay Orders API to create an order and return order id and amount.
        // Here we return a stub response the frontend can use to trigger Razorpay checkout.
        return ResponseEntity.ok(Map.of(
                "razorpayOrderId", "rzp_order_stub_" + order.getId(),
                "amount", order.getTotalAmount().multiply(new BigDecimal(100)).longValue(), // paise
                "currency", "INR",
                "orderId", order.getId()
        ));
    }

    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(@RequestHeader Map<String,String> headers, @RequestBody Map<String,Object> payload) {
        // Validate signature header in production.
        // Update payment & order status based on provider payload.
        return ResponseEntity.ok(Map.of("message","webhook received"));
    }
}
