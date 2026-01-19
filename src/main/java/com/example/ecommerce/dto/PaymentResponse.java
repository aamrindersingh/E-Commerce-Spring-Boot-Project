package com.example.ecommerce.dto;

import com.example.ecommerce.model.Payment;

import java.time.Instant;

public class PaymentResponse {
    
    private String paymentId;
    private String orderId;
    private Double amount;
    private String status;
    private Instant createdAt;
    
    public PaymentResponse() {}
    
    public PaymentResponse(String paymentId, String orderId, Double amount, String status, Instant createdAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    
    public static PaymentResponse fromPayment(Payment payment) {
        return new PaymentResponse(
            payment.getPaymentId(),
            payment.getOrderId(),
            payment.getAmount(),
            payment.getStatus(),
            payment.getCreatedAt()
        );
    }
}
