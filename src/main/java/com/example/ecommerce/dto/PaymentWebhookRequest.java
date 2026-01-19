package com.example.ecommerce.dto;

public class PaymentWebhookRequest {
    
    private String orderId;
    private String paymentId;
    private String status; // SUCCESS, FAILED
    private Double amount;
    
    public PaymentWebhookRequest() {}
    
    public PaymentWebhookRequest(String orderId, String paymentId, String status, Double amount) {
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.status = status;
        this.amount = amount;
    }
    
    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    // Builder pattern
    public static Builder builder() { return new Builder(); }
    
    public static class Builder {
        private String orderId;
        private String paymentId;
        private String status;
        private Double amount;
        
        public Builder orderId(String orderId) { this.orderId = orderId; return this; }
        public Builder paymentId(String paymentId) { this.paymentId = paymentId; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder amount(Double amount) { this.amount = amount; return this; }
        
        public PaymentWebhookRequest build() {
            return new PaymentWebhookRequest(orderId, paymentId, status, amount);
        }
    }
}
