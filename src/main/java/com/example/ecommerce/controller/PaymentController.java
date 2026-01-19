package com.example.ecommerce.controller;

import com.example.ecommerce.dto.ApiResponse;
import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentResponse;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentService paymentService;
    
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    /**
     * POST /api/payments/create - Create payment for order
     */
    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("POST /api/payments/create - Creating payment for order: {}", request.getOrderId());
        try {
            Payment payment = paymentService.createPayment(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(PaymentResponse.fromPayment(payment));
        } catch (RuntimeException e) {
            log.error("Error creating payment: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * GET /api/payments/{orderId} - Get payment by order ID
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getPaymentByOrderId(@PathVariable String orderId) {
        log.info("GET /api/payments/{} - Fetching payment", orderId);
        return paymentService.getPaymentByOrderId(orderId)
                .map(payment -> ResponseEntity.ok((Object) PaymentResponse.fromPayment(payment)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Payment not found for order: " + orderId)));
    }
}
