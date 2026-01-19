package com.example.ecommerce.dto;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Payment;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class OrderResponse {
    
    private String id;
    private String userId;
    private Double totalAmount;
    private String status;
    private Instant createdAt;
    private List<OrderItemResponse> items;
    private PaymentInfo payment;
    
    public OrderResponse() {}
    
    public OrderResponse(String id, String userId, Double totalAmount, String status,
                        Instant createdAt, List<OrderItemResponse> items, PaymentInfo payment) {
        this.id = id;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
        this.payment = payment;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    
    public List<OrderItemResponse> getItems() { return items; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }
    
    public PaymentInfo getPayment() { return payment; }
    public void setPayment(PaymentInfo payment) { this.payment = payment; }
    
    public static class OrderItemResponse {
        private String productId;
        private Integer quantity;
        private Double price;
        
        public OrderItemResponse() {}
        
        public OrderItemResponse(String productId, Integer quantity, Double price) {
            this.productId = productId;
            this.quantity = quantity;
            this.price = price;
        }
        
        // Getters and Setters
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        
        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
    }
    
    public static class PaymentInfo {
        private String id;
        private String status;
        private Double amount;
        
        public PaymentInfo() {}
        
        public PaymentInfo(String id, String status, Double amount) {
            this.id = id;
            this.status = status;
            this.amount = amount;
        }
        
        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
    }
    
    public static OrderResponse fromOrder(Order order, Payment payment) {
        List<OrderItemResponse> itemResponses = order.getItems() != null 
            ? order.getItems().stream()
                .map(item -> new OrderItemResponse(
                    item.getProductId(),
                    item.getQuantity(),
                    item.getPrice()))
                .collect(Collectors.toList())
            : List.of();
        
        PaymentInfo paymentInfo = payment != null 
            ? new PaymentInfo(payment.getId(), payment.getStatus(), payment.getAmount())
            : null;
        
        return new OrderResponse(
            order.getId(),
            order.getUserId(),
            order.getTotalAmount(),
            order.getStatus(),
            order.getCreatedAt(),
            itemResponses,
            paymentInfo
        );
    }
}
