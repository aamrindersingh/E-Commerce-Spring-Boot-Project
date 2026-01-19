# E-Commerce Backend API

A minimal e-commerce backend system built with Spring Boot and MongoDB.

## Features

- Product Management (Create, List)
- Shopping Cart (Add, View, Clear)
- Order Management (Create from Cart, View)
- Payment Processing (Mock Payment Service with Webhook)
- Order Status Updates after Payment

## Tech Stack

- Java 17+
- Spring Boot 3.2.0
- Spring Data MongoDB
- Maven

## Project Structure

```
com.example.ecommerce
├── controller/
│   ├── ProductController.java
│   ├── CartController.java
│   ├── OrderController.java
│   └── PaymentController.java
├── service/
│   ├── ProductService.java
│   ├── CartService.java
│   ├── OrderService.java
│   └── PaymentService.java
├── repository/
│   ├── ProductRepository.java
│   ├── CartRepository.java
│   ├── OrderRepository.java
│   └── PaymentRepository.java
├── model/
│   ├── User.java
│   ├── Product.java
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── Payment.java
├── dto/
│   ├── AddToCartRequest.java
│   ├── CreateOrderRequest.java
│   ├── PaymentRequest.java
│   └── PaymentWebhookRequest.java
├── webhook/
│   └── PaymentWebhookController.java
└── EcommerceApplication.java
```

## Setup & Run

```bash
mvn spring-boot:run
```

Application runs on: `http://localhost:8080`

## API Endpoints

### Product APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create a new product |
| GET | `/api/products` | Get all products |

### Cart APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/cart/add` | Add item to cart |
| GET | `/api/cart/{userId}` | Get user's cart |
| DELETE | `/api/cart/{userId}/clear` | Clear user's cart |

### Order APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders/{orderId}` | Get order details |

### Payment APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/create` | Create payment for order |

### Webhook API
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/webhooks/payment` | Payment webhook callback |

## Sample Requests

### Create Product
```json
POST /api/products
{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

### Add to Cart
```json
POST /api/cart/add
{
  "userId": "user123",
  "productId": "prod123",
  "quantity": 2
}
```

### Create Order
```json
POST /api/orders
{
  "userId": "user123"
}
```

### Create Payment
```json
POST /api/payments/create
{
  "orderId": "order123",
  "amount": 100000.0
}
```

## Order Flow

1. Create Products → `POST /api/products`
2. Add to Cart → `POST /api/cart/add`
3. View Cart → `GET /api/cart/{userId}`
4. Create Order → `POST /api/orders`
5. Create Payment → `POST /api/payments/create`
6. Webhook auto-triggers after 3 seconds
7. Check Order → `GET /api/orders/{orderId}` (status: PAID)
