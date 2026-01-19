package com.example.ecommerce.service;

import com.example.ecommerce.dto.CreateProductRequest;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    
    private final ProductRepository productRepository;
    
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    public Product createProduct(CreateProductRequest request) {
        log.info("Creating product: {}", request.getName());
        
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .build();
        
        Product savedProduct = productRepository.save(product);
        log.info("Product created with ID: {}", savedProduct.getId());
        
        return savedProduct;
    }
    
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }
    
    public Optional<Product> getProductById(String id) {
        log.info("Fetching product with ID: {}", id);
        return productRepository.findById(id);
    }
    
    public List<Product> searchProducts(String query) {
        log.info("Searching products with query: {}", query);
        return productRepository.findByNameContainingIgnoreCase(query);
    }
    
    public boolean updateStock(String productId, int quantityChange) {
        log.info("Updating stock for product {}: {}", productId, quantityChange);
        
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isEmpty()) {
            log.error("Product not found: {}", productId);
            return false;
        }
        
        Product product = optionalProduct.get();
        int newStock = product.getStock() + quantityChange;
        
        if (newStock < 0) {
            log.error("Insufficient stock for product: {}", productId);
            return false;
        }
        
        product.setStock(newStock);
        productRepository.save(product);
        log.info("Stock updated for product {}: new stock = {}", productId, newStock);
        
        return true;
    }
    
    public boolean hasStock(String productId, int quantity) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isEmpty()) {
            return false;
        }
        return optionalProduct.get().getStock() >= quantity;
    }
}
