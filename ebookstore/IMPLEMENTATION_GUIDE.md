# E-Bookstore Implementation Guide

## ✅ Completed Components (Ready to Use)

### 1. Exception Handling ✓
- `ResourceNotFoundException.java` - For 404 errors
- `BadRequestException.java` - For 400 errors  
- `UnauthorizedException.java` - For 401 errors
- `ErrorResponse.java` - Standardized error response DTO
- `GlobalExceptionHandler.java` - Centralized exception handling with @RestControllerAdvice

### 2. Security & Authentication ✓
- `JwtTokenProvider.java` - JWT token generation and validation
- `UserPrincipal.java` - Spring Security UserDetails implementation
- `CustomUserDetailsService.java` - Load user for authentication
- `JwtAuthenticationFilter.java` - Filter to validate JWT on each request
- `SecurityConfig.java` - Complete Spring Security configuration

## 📝 Remaining Implementation Steps

### Step 1: Create DTOs (Data Transfer Objects)

#### Request DTOs (`com.ebookstore.dto.request`)

```java
// LoginRequest.java
@Data
public class LoginRequest {
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    private String password;
}

// RegisterRequest.java
@Data
public class RegisterRequest {
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    @Size(min = 8)
    private String password;
    
    @NotBlank
    private String firstName;
    
    @NotBlank
    private String lastName;
    
    private String phone;
}

// AddToCartRequest.java
@Data
public class AddToCartRequest {
    @NotBlank
    private String productId;
    
    @Min(1)
    private Integer quantity;
}

// CreateOrderRequest.java
@Data
public class CreateOrderRequest {
    @NotBlank
    private String addressId;
    
    @NotBlank
    private String paymentMethodId;
    
    @Min(0)
    private Integer giftPoints = 0;
    
    private String notes;
}

// AddressRequest.java
@Data
public class AddressRequest {
    @NotBlank
    private String fullName;
    
    @NotBlank
    private String addressLine1;
    
    private String addressLine2;
    
    @NotBlank
    private String city;
    
    @NotBlank
    private String state;
    
    @NotBlank
    private String postalCode;
    
    @NotBlank
    private String country;
    
    @NotBlank
    private String phone;
    
    private Boolean isDefault = false;
}
```

#### Response DTOs (`com.ebookstore.dto.response`)

```java
// AuthResponse.java
@Data
@Builder
public class AuthResponse {
    private String token;
    private String type = "Bearer";
    private UserResponse user;
}

// UserResponse.java
@Data
@Builder
public class UserResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Integer giftPoints;
    private LocalDateTime createdAt;
}

// ProductResponse.java
@Data
@Builder
public class ProductResponse {
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String currency;
    private String imageUrl;
    private String categoryId;
    private String brandId;
    private Boolean inStock;
    private Double rating;
    private Integer reviewCount;
}

// CartResponse.java
@Data
@Builder
public class CartResponse {
    private String id;
    private List<CartItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal total;
    private String currency;
    private Integer itemCount;
}

// PageResponse.java (Generic)
@Data
@Builder
public class PageResponse<T> {
    private List<T> content;
    private int currentPage;
    private int totalPages;
    private long totalItems;
    private int pageSize;
    private boolean hasNext;
    private boolean hasPrevious;
    
    public PageResponse(Page<T> page) {
        this.content = page.getContent();
        this.currentPage = page.getNumber();
        this.totalPages = page.getTotalPages();
        this.totalItems = page.getTotalElements();
        this.pageSize = page.getSize();
        this.hasNext = page.hasNext();
        this.hasPrevious = page.hasPrevious();
    }
}
```

### Step 2: Create Services

#### AuthService.java
```java
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final CartRepository cartRepository;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .giftPoints(0)
                .build();

        user = userRepository.save(user);

        // Create cart for user
        Cart cart = Cart.builder()
                .user(user)
                .build();
        cartRepository.save(cart);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);

        return AuthResponse.builder()
                .token(token)
                .user(mapToUserResponse(user))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return AuthResponse.builder()
                .token(token)
                .user(mapToUserResponse(user))
                .build();
    }
    
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .giftPoints(user.getGiftPoints())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
```

#### ProductService.java
```java
@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public Page<ProductResponse> searchProducts(
            String query, String categoryId, String brandId,
            BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        
        Page<Product> products = productRepository.searchProducts(
                query, categoryId, brandId, minPrice, maxPrice, pageable);
        
        return products.map(this::mapToResponse);
    }

    public ProductResponse getProductById(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return mapToResponse(product);
    }

    public List<ProductResponse> getRelatedProducts(String productId, int limit) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        List<Product> related = productRepository.findRelatedProducts(
                product.getCategory().getId(), PageRequest.of(0, limit));
        
        return related.stream()
                .filter(p -> !p.getId().equals(productId))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .currency(product.getCurrency())
                .imageUrl(product.getImageUrl())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .brandId(product.getBrand() != null ? product.getBrand().getId() : null)
                .inStock(product.getInStock())
                .rating(product.getRating())
                .reviewCount(product.getReviewCount())
                .build();
    }
}
```

#### CartService.java
```java
@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartResponse getCart(String userId) {
        Cart cart = getOrCreateCart(userId);
        return mapToResponse(cart);
    }

    public CartResponse addToCart(String userId, AddToCartRequest request) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));

        Optional<CartItem> existingItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), product.getId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .price(product.getPrice())
                    .build();
            cart.getItems().add(newItem);
            cartItemRepository.save(newItem);
        }

        return mapToResponse(cart);
    }

    public CartResponse updateCartItem(String userId, String itemId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to user");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return mapToResponse(cart);
    }

    public CartResponse removeFromCart(String userId, String itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to user");
        }

        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        return mapToResponse(cart);
    }

    public void clearCart(String userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .user(User.builder().id(userId).build())
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    private CartResponse mapToResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .items(cart.getItems().stream()
                        .map(this::mapItemToResponse)
                        .collect(Collectors.toList()))
                .subtotal(cart.getSubtotal())
                .total(cart.getTotal())
                .currency(cart.getCurrency())
                .itemCount(cart.getItemCount())
                .build();
    }

    private CartItemResponse mapItemToResponse(CartItem item) {
        return CartItemResponse.builder()
                .id(item.getId())
                .product(mapProductToResponse(item.getProduct()))
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subtotal(item.getSubtotal())
                .build();
    }
}
```

### Step 3: Create Controllers

#### AuthController.java
```java
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
```

#### ProductController.java
```java
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<ProductResponse> products = productService.searchProducts(
                query, categoryId, brandId, minPrice, maxPrice, pageable);
        
        return ResponseEntity.ok(new PageResponse<>(products));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/{id}/related")
    public ResponseEntity<List<ProductResponse>> getRelatedProducts(
            @PathVariable String id,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(productService.getRelatedProducts(id, limit));
    }
}
```

#### CartController.java
```java
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(cartService.getCart(currentUser.getId()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addToCart(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addToCart(currentUser.getId(), request));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable String itemId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateCartItem(currentUser.getId(), itemId, quantity));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeFromCart(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable String itemId) {
        return ResponseEntity.ok(cartService.removeFromCart(currentUser.getId(), itemId));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal UserPrincipal currentUser) {
        cartService.clearCart(currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
```

## 🚀 Quick Start

1. **Build the project:**
```bash
cd ebookstore
mvn clean install
```

2. **Run the application:**
```bash
mvn spring-boot:run
```

3. **Access Swagger UI:**
http://localhost:8080/v1/swagger-ui.html

4. **Test Authentication:**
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

## 📚 Additional Services to Implement

Follow the same pattern for:
- `OrderService` - Order creation, history, buy again
- `AddressService` - CRUD operations for addresses
- `PaymentService` - Payment method management
- `CategoryService` - Category operations
- `BrandService` - Brand operations
- `UserService` - User profile management

## 🧪 Testing

Create test classes in `src/test/java/com/ebookstore`:
- Unit tests for services using Mockito
- Integration tests for repositories
- API tests for controllers using MockMvc

## 📦 Deployment

1. Update `application-prod.yml` with production database
2. Build JAR: `mvn clean package`
3. Run: `java -jar target/ebookstore-api-1.0.0.jar`

## ✅ Checklist

- [x] Project structure
- [x] Domain models
- [x] Repositories
- [x] Exception handling
- [x] Security configuration
- [ ] All DTOs
- [ ] All Services
- [ ] All Controllers
- [ ] Unit tests
- [ ] Integration tests
- [ ] Sample data
- [ ] API documentation