package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.ApiResponse;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentWebhookController.class);
    
    private final PaymentService paymentService;
    
    public PaymentWebhookController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    /**
     * POST /api/webhooks/payment - Receive payment webhook callback
     */
    @PostMapping("/payment")
    public ResponseEntity<?> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        log.info("POST /api/webhooks/payment - Received webhook: orderId={}, status={}", 
                request.getOrderId(), request.getStatus());
        try {
            paymentService.handlePaymentWebhook(request);
            return ResponseEntity.ok(Map.of("message", "Webhook processed successfully"));
        } catch (RuntimeException e) {
            log.error("Error processing webhook: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
