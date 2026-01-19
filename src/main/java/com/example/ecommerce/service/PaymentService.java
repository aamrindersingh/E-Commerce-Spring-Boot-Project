package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    
    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
                         OrderService orderService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }
    
    public Payment createPayment(PaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderId());
        
        // Validate order exists and is in CREATED status
        Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Order not found: " + request.getOrderId());
        }
        
        Order order = orderOpt.get();
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED status");
        }
        
        // Check if payment already exists
        Optional<Payment> existingPayment = paymentRepository.findByOrderId(request.getOrderId());
        if (existingPayment.isPresent()) {
            log.warn("Payment already exists for order: {}", request.getOrderId());
            return existingPayment.get();
        }
        
        // Create payment
        String paymentId = "pay_mock_" + UUID.randomUUID().toString().substring(0, 8);
        
        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .status("PENDING")
                .paymentId(paymentId)
                .createdAt(Instant.now())
                .build();
        
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created with ID: {}", savedPayment.getPaymentId());
        
        // Trigger mock payment processing (async)
        processMockPayment(savedPayment);
        
        return savedPayment;
    }
    
    @Async
    public void processMockPayment(Payment payment) {
        log.info("Processing mock payment: {}", payment.getPaymentId());
        
        try {
            // Simulate payment processing delay (3 seconds)
            Thread.sleep(3000);
            
            // Call webhook endpoint
            PaymentWebhookRequest webhookRequest = PaymentWebhookRequest.builder()
                    .orderId(payment.getOrderId())
                    .paymentId(payment.getPaymentId())
                    .status("SUCCESS")
                    .amount(payment.getAmount())
                    .build();
            
            // Directly call the webhook handler
            handlePaymentWebhook(webhookRequest);
            
            log.info("Mock payment processed successfully: {}", payment.getPaymentId());
            
        } catch (InterruptedException e) {
            log.error("Mock payment processing interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
    
    public void handlePaymentWebhook(PaymentWebhookRequest request) {
        log.info("Handling payment webhook: orderId={}, status={}", 
                request.getOrderId(), request.getStatus());
        
        // Update payment status
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(request.getOrderId());
        if (paymentOpt.isEmpty()) {
            log.error("Payment not found for order: {}", request.getOrderId());
            throw new RuntimeException("Payment not found for order: " + request.getOrderId());
        }
        
        Payment payment = paymentOpt.get();
        payment.setStatus(request.getStatus());
        paymentRepository.save(payment);
        log.info("Payment status updated to: {}", request.getStatus());
        
        // Update order status based on payment status
        String orderStatus = "SUCCESS".equals(request.getStatus()) ? "PAID" : "FAILED";
        orderService.updateOrderStatus(request.getOrderId(), orderStatus);
        log.info("Order status updated to: {}", orderStatus);
    }
    
    public Optional<Payment> getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
}
