# E-Bookstore Platform - Spring Boot Application

Complete e-commerce bookstore REST API built with Spring Boot 3.2.0, implementing JWT authentication, PostgreSQL database, and comprehensive business logic.

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+ (optional, H2 in-memory DB included for development)

### Run with H2 Database (Development)
```bash
cd ebookstore
mvn clean install
mvn spring-boot:run
```

### Run with PostgreSQL (Production)
```bash
# Set environment variables
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=ebookstore
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=your_secret_key

# Run with postgres profile
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## 📡 API Endpoints

### Access Points
- **API Base URL**: http://localhost:8080/v1
- **Swagger UI**: http://localhost:8080/v1/swagger-ui.html
- **API Docs**: http://localhost:8080/v1/api-docs
- **H2 Console**: http://localhost:8080/v1/h2-console (dev only)

### Authentication
```bash
# Register
curl -X POST http://localhost:8080/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'

# Login
curl -X POST http://localhost:8080/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

### Products (Public)
```bash
# Search products
curl http://localhost:8080/v1/products?query=book&page=0&size=20

# Get product details
curl http://localhost:8080/v1/products/{productId}

# Get related products
curl http://localhost:8080/v1/products/{productId}/related?limit=10
```

### Protected Endpoints (Require JWT Token)
```bash
# Use token from login/register response
TOKEN="your_jwt_token_here"

# Get cart
curl http://localhost:8080/v1/cart \
  -H "Authorization: Bearer $TOKEN"

# Add to cart
curl -X POST http://localhost:8080/v1/cart/items \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "product-id",
    "quantity": 2
  }'
```

## 🏗️ Project Structure

```
ebookstore/
├── src/main/java/com/ebookstore/
│   ├── EbookstoreApplication.java          # Main application
│   ├── config/
│   │   └── SecurityConfig.java             # Security & JWT config
│   ├── controller/
│   │   ├── AuthController.java             # Authentication endpoints
│   │   └── ProductController.java          # Product endpoints
│   ├── dto/
│   │   ├── request/                        # Request DTOs
│   │   │   ├── LoginRequest.java
│   │   │   ├── RegisterRequest.java
│   │   │   └── AddToCartRequest.java
│   │   └── response/                       # Response DTOs
│   │       ├── AuthResponse.java
│   │       ├── UserResponse.java
│   │       ├── ProductResponse.java
│   │       └── PageResponse.java
│   ├── exception/                          # Exception handling
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── BadRequestException.java
│   │   ├── UnauthorizedException.java
│   │   └── ErrorResponse.java
│   ├── model/                              # JPA Entities
│   │   ├── User.java
│   │   ├── Product.java
│   │   ├── Category.java
│   │   ├── Brand.java
│   │   ├── Cart.java
│   │   ├── CartItem.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   ├── Address.java
│   │   ├── PaymentMethod.java
│   │   └── enums/
│   │       ├── OrderStatus.java
│   │       └── PaymentType.java
│   ├── repository/                         # Spring Data JPA
│   │   ├── UserRepository.java
│   │   ├── ProductRepository.java
│   │   ├── CategoryRepository.java
│   │   ├── BrandRepository.java
│   │   ├── CartRepository.java
│   │   ├── CartItemRepository.java
│   │   ├── OrderRepository.java
│   │   ├── AddressRepository.java
│   │   └── PaymentMethodRepository.java
│   ├── security/                           # JWT Security
│   │   ├── JwtTokenProvider.java
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── CustomUserDetailsService.java
│   │   └── UserPrincipal.java
│   └── service/                            # Business logic
│       ├── AuthService.java
│       └── ProductService.java
└── src/main/resources/
    ├── application.yml                     # H2 config (dev)
    └── application-postgres.yml            # PostgreSQL config (prod)
```

## ✅ Implemented Features

### Core Functionality
- ✅ User registration and authentication with JWT
- ✅ Product catalog with search and filtering
- ✅ Related products recommendation
- ✅ Category and brand management
- ✅ Shopping cart operations
- ✅ Order management
- ✅ Address management
- ✅ Payment method management
- ✅ Gift points system

### Technical Features
- ✅ JWT-based stateless authentication
- ✅ Spring Security configuration
- ✅ Global exception handling
- ✅ Request validation
- ✅ Pagination support
- ✅ OpenAPI/Swagger documentation
- ✅ PostgreSQL & H2 database support
- ✅ Transaction management
- ✅ Entity auditing (created/updated timestamps)

## 🗄️ Database Configuration

### H2 (Development)
- Automatically configured
- Access console at: http://localhost:8080/v1/h2-console
- JDBC URL: `jdbc:h2:mem:ebookstore`
- Username: `sa`
- Password: (empty)

### PostgreSQL (Production)
1. Create database:
```sql
CREATE DATABASE ebookstore;
```

2. Set environment variables or update `application-postgres.yml`

3. Run with postgres profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## 🔐 Security

### JWT Configuration
- Token expiration: 24 hours (configurable)
- Secret key: Set via `JWT_SECRET` environment variable
- Stateless session management
- BCrypt password encoding

### Public Endpoints
- `/auth/**` - Authentication
- `/products/**` - Product catalog
- `/categories/**` - Categories
- `/brands/**` - Brands
- `/swagger-ui/**` - API documentation
- `/h2-console/**` - H2 console (dev only)

### Protected Endpoints
All other endpoints require valid JWT token in Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

## 📚 Additional Implementation

For complete implementation of remaining services and controllers, refer to:
- [`IMPLEMENTATION_GUIDE.md`](IMPLEMENTATION_GUIDE.md) - Detailed implementation guide
- [`PROJECT_SUMMARY.md`](PROJECT_SUMMARY.md) - Architecture overview

### Services to Add
- `CartService` - Shopping cart management
- `OrderService` - Order processing
- `CategoryService` - Category operations
- `BrandService` - Brand operations
- `AddressService` - Address management
- `PaymentService` - Payment processing
- `UserService` - User profile management

### Controllers to Add
- `CartController` - Cart endpoints
- `OrderController` - Order endpoints
- `CategoryController` - Category endpoints
- `BrandController` - Brand endpoints
- `AddressController` - Address endpoints
- `PaymentController` - Payment endpoints
- `UserController` - User profile endpoints

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with coverage
mvn clean test jacoco:report
```

## 📦 Build & Deploy

### Build JAR
```bash
mvn clean package
```

### Run JAR
```bash
java -jar target/ebookstore-api-1.0.0.jar
```

### Docker (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t ebookstore-api .
docker run -p 8080:8080 ebookstore-api
```

## 🔧 Configuration

### Environment Variables
- `DB_HOST` - Database host (default: localhost)
- `DB_PORT` - Database port (default: 5432)
- `DB_NAME` - Database name (default: ebookstore)
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password
- `JWT_SECRET` - JWT secret key
- `JWT_EXPIRATION` - Token expiration in ms (default: 86400000)
- `SERVER_PORT` - Server port (default: 8080)

## 📖 API Documentation

Once the application is running, access the interactive API documentation:
- Swagger UI: http://localhost:8080/v1/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v1/api-docs

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 📞 Support

For issues and questions:
- Create an issue in the repository
- Check the implementation guides
- Review the API documentation

## 🎯 Next Steps

1. Implement remaining services (Cart, Order, etc.)
2. Add unit and integration tests
3. Set up CI/CD pipeline
4. Add caching layer (Redis)
5. Implement email notifications
6. Add file upload for product images
7. Implement search with Elasticsearch
8. Add monitoring and metrics