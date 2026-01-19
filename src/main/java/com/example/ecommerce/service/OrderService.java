package com.example.ecommerce.service;

import com.example.ecommerce.dto.CreateOrderRequest;
import com.example.ecommerce.dto.OrderResponse;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {
    
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final CartService cartService;
    private final ProductService productService;
    
    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                       PaymentRepository paymentRepository, CartService cartService,
                       ProductService productService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
        this.cartService = cartService;
        this.productService = productService;
    }
    
    public Order createOrder(CreateOrderRequest request) {
        log.info("Creating order for user: {}", request.getUserId());
        
        // Get cart items
        List<CartItem> cartItems = cartService.getCartItemsByUserId(request.getUserId());
        
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Validate stock and calculate total
        double totalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (CartItem cartItem : cartItems) {
            Optional<Product> productOpt = productRepository.findById(cartItem.getProductId());
            if (productOpt.isEmpty()) {
                throw new RuntimeException("Product not found: " + cartItem.getProductId());
            }
            
            Product product = productOpt.get();
            
            // Check stock
            if (!productService.hasStock(product.getId(), cartItem.getQuantity())) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }
            
            // Calculate item total
            double itemTotal = product.getPrice() * cartItem.getQuantity();
            totalAmount += itemTotal;
            
            // Create order item
            OrderItem orderItem = OrderItem.builder()
                    .id(UUID.randomUUID().toString())
                    .productId(product.getId())
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();
            
            orderItems.add(orderItem);
        }
        
        // Create order
        Order order = Order.builder()
                .userId(request.getUserId())
                .totalAmount(totalAmount)
                .status("CREATED")
                .createdAt(Instant.now())
                .items(orderItems)
                .build();
        
        Order savedOrder = orderRepository.save(order);
        log.info("Order created with ID: {}", savedOrder.getId());
        
        // Update stock for all items
        for (CartItem cartItem : cartItems) {
            productService.updateStock(cartItem.getProductId(), -cartItem.getQuantity());
        }
        
        // Clear cart
        cartService.clearCart(request.getUserId());
        log.info("Cart cleared for user: {}", request.getUserId());
        
        return savedOrder;
    }
    
    public Optional<OrderResponse> getOrderById(String orderId) {
        log.info("Fetching order: {}", orderId);
        
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Order order = orderOpt.get();
        
        // Get payment info
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(orderId);
        Payment payment = paymentOpt.orElse(null);
        
        return Optional.of(OrderResponse.fromOrder(order, payment));
    }
    
    public List<OrderResponse> getOrdersByUserId(String userId) {
        log.info("Fetching orders for user: {}", userId);
        
        List<Order> orders = orderRepository.findByUserId(userId);
        List<OrderResponse> responses = new ArrayList<>();
        
        for (Order order : orders) {
            Optional<Payment> paymentOpt = paymentRepository.findByOrderId(order.getId());
            Payment payment = paymentOpt.orElse(null);
            responses.add(OrderResponse.fromOrder(order, payment));
        }
        
        return responses;
    }
    
    public void updateOrderStatus(String orderId, String status) {
        log.info("Updating order {} status to: {}", orderId, status);
        
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            orderRepository.save(order);
            log.info("Order status updated successfully");
        } else {
            log.error("Order not found: {}", orderId);
            throw new RuntimeException("Order not found: " + orderId);
        }
    }
    
    public Order cancelOrder(String orderId) {
        log.info("Cancelling order: {}", orderId);
        
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Order not found: " + orderId);
        }
        
        Order order = orderOpt.get();
        
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Cannot cancel order with status: " + order.getStatus());
        }
        
        // Restore stock
        for (OrderItem item : order.getItems()) {
            productService.updateStock(item.getProductId(), item.getQuantity());
        }
        
        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }
}
