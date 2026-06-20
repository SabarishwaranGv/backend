package com.matrimony.payment_service.controller;

import com.matrimony.payment_service.service.PaymentService;
import com.razorpay.RazorpayException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments") // Gateway proxies this endpoint cluster context via /payment-service/api/payments/**
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity<String> createOrder(
            @RequestParam String username,
            @RequestParam int amount) {
        log.info("POST /api/payments/create-order | user: {} | amount: {}", username, amount);
        try {
            String orderJson = paymentService.createOrder(username, amount);
            return ResponseEntity.ok(orderJson);
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed for user {}: {}", username, e.getMessage());
            return ResponseEntity.internalServerError().body("Payment gateway error: " + e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody Map<String, String> response) {
        log.info("POST /api/payments/verify | orderId: {}", response.get("razorpay_order_id"));
        String result = paymentService.verifyPayment(response);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status/{username}")
    public ResponseEntity<Boolean> getStatus(@PathVariable String username) {
        log.info("GET /api/payments/status/{}", username);
        return ResponseEntity.ok(paymentService.getSubscriptionStatus(username));
    }
}