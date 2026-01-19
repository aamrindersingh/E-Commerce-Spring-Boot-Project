package com.example.ecommerce.service;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    
    private static final Logger log = LoggerFactory.getLogger(CartService.class);
    
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    
    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }
    
    public CartItem addToCart(AddToCartRequest request) {
        log.info("Adding to cart: userId={}, productId={}, quantity={}", 
                request.getUserId(), request.getProductId(), request.getQuantity());
        
        // Check if product exists
        Optional<Product> productOpt = productRepository.findById(request.getProductId());
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found: " + request.getProductId());
        }
        
        Product product = productOpt.get();
        
        // Check stock availability
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
        }
        
        // Check if item already in cart
        Optional<CartItem> existingItem = cartRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());
        
        CartItem cartItem;
        if (existingItem.isPresent()) {
            // Update quantity
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("Insufficient stock for total quantity. Available: " + product.getStock());
            }
            
            cartItem.setQuantity(newQuantity);
            log.info("Updated cart item quantity: {}", newQuantity);
        } else {
            // Create new cart item
            cartItem = CartItem.builder()
                    .userId(request.getUserId())
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .build();
            log.info("Created new cart item");
        }
        
        return cartRepository.save(cartItem);
    }
    
    public List<CartItemResponse> getCartByUserId(String userId) {
        log.info("Fetching cart for user: {}", userId);
        
        List<CartItem> cartItems = cartRepository.findByUserId(userId);
        List<CartItemResponse> responses = new ArrayList<>();
        
        for (CartItem item : cartItems) {
            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            if (productOpt.isPresent()) {
                responses.add(CartItemResponse.fromCartItem(item, productOpt.get()));
            }
        }
        
        log.info("Found {} items in cart for user: {}", responses.size(), userId);
        return responses;
    }
    
    public List<CartItem> getCartItemsByUserId(String userId) {
        return cartRepository.findByUserId(userId);
    }
    
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);
        cartRepository.deleteByUserId(userId);
        log.info("Cart cleared for user: {}", userId);
    }
}
