package com.example.ecommerce.model;

import org.springframework.data.annotation.Id;

public class OrderItem {
    
    @Id
    private String id;
    private String orderId;
    private String productId;
    private Integer quantity;
    private Double price;
    
    public OrderItem() {}
    
    public OrderItem(String id, String orderId, String productId, Integer quantity, Double price) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    // Builder pattern
    public static Builder builder() { return new Builder(); }
    
    public static class Builder {
        private String id;
        private String orderId;
        private String productId;
        private Integer quantity;
        private Double price;
        
        public Builder id(String id) { this.id = id; return this; }
        public Builder orderId(String orderId) { this.orderId = orderId; return this; }
        public Builder productId(String productId) { this.productId = productId; return this; }
        public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public Builder price(Double price) { this.price = price; return this; }
        
        public OrderItem build() {
            return new OrderItem(id, orderId, productId, quantity, price);
        }
    }
}
