# قرارداد دقیق پیاده‌سازی و مدل دامنه

این فایل مستقیماً از کلاس‌های Java کامپایل‌شده استخراج شده است. نام کلاس‌ها، نام فیلدها، نوع داده‌ها، سازنده‌ها و امضای متدهای عمومی و کمکی را دقیقاً مطابق کد نشان می‌دهد. برای تطبیق نسخه طراحی با کد، این فهرست را در کنار سند مدل دامنه استفاده می‌کنم.

## معماری

| بخش | نقش |
|---|---|
| `com.onlinestore.model` | Entity، Value Object، Enum و قوانین داخلی |
| `com.onlinestore.service` | اجرای سناریوها، احراز دسترسی، نگهداری Map و درگاه شبیه‌سازی |
| `com.onlinestore.cli` | منوها، ورودی و خروجی ترمینال |
| `com.onlinestore.Main` | ساخت وابستگی‌ها و شروع برنامه |

## مشخصات واقعی همه کلاس‌ها

توجه: خروجی زیر همه فیلدها و سازنده‌ها را نیز نشان می‌دهد؛ بنابراین متدهای کمکی خصوصی، getterها و امضاهای جدید هم پنهان نشده‌اند.

### `com.onlinestore.Main`

```java
Compiled from "Main.java"
public class com.onlinestore.Main {
  public com.onlinestore.Main();
  public static void main(java.lang.String[]);
}
```

### `com.onlinestore.cli.ShopCLI`

```java
Compiled from "ShopCLI.java"
public class com.onlinestore.cli.ShopCLI {
  private final java.util.Scanner scanner;
  private final com.onlinestore.service.UserService userService;
  private final com.onlinestore.service.ProductService productService;
  private final com.onlinestore.service.CartService cartService;
  private final com.onlinestore.service.OrderService orderService;
  private final com.onlinestore.service.PaymentService paymentService;
  private final com.onlinestore.service.ReviewService reviewService;
  private com.onlinestore.model.Session currentSession;
  public com.onlinestore.cli.ShopCLI(java.util.Scanner, com.onlinestore.service.UserService, com.onlinestore.service.ProductService, com.onlinestore.service.CartService, com.onlinestore.service.OrderService, com.onlinestore.service.PaymentService, com.onlinestore.service.ReviewService);
  public void start();
  public void showGuestMenu();
  public void showCustomerMenu();
  public void showAdminMenu();
  public void handleRegistration();
  public void handleLogin();
  public void handleLogout();
  public void handleProfile();
  public void handleAddresses();
  public void handleCatalog();
  public void handleCart();
  public void handleCheckout();
  public void handlePayments();
  public void handleOrderHistory();
  public void handleReviews();
  public void handleAdminProducts();
  public void handleAdminOrders();
  public int readChoice();
  private java.lang.String currentUserId();
  private java.lang.String prompt(java.lang.String);
  private int readInt(java.lang.String);
  private java.math.BigDecimal money(java.lang.String);
  private java.math.BigDecimal optionalMoney(java.lang.String);
  private com.onlinestore.model.Address readAddress(java.lang.String);
  private void handlePasswordReset();
  private void printProducts(java.util.List<com.onlinestore.model.Product>);
  private void printProduct(com.onlinestore.model.Product);
  private void printCart(com.onlinestore.model.ShoppingCart);
  private void printOrders(java.util.List<com.onlinestore.model.Order>);
  private void printOrderDetails(com.onlinestore.model.Order);
  private static void lambda$printOrderDetails$1(com.onlinestore.model.OrderItem);
  private static void lambda$handleCatalog$0(com.onlinestore.model.Category);
}
```

### `com.onlinestore.model.Address`

```java
Compiled from "Address.java"
public final class com.onlinestore.model.Address {
  private final java.lang.String id;
  private final java.lang.String recipientName;
  private final java.lang.String phone;
  private final java.lang.String province;
  private final java.lang.String city;
  private final java.lang.String street;
  private final java.lang.String postalCode;
  public com.onlinestore.model.Address(java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public void validate();
  private static boolean isBlank(java.lang.String);
  public java.lang.String getId();
  public java.lang.String getRecipientName();
  public java.lang.String getPhone();
  public java.lang.String getProvince();
  public java.lang.String getCity();
  public java.lang.String getStreet();
  public java.lang.String getPostalCode();
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
}
```

### `com.onlinestore.model.CartItem`

```java
Compiled from "CartItem.java"
public class com.onlinestore.model.CartItem {
  private final java.lang.String productId;
  private final java.lang.String productName;
  private final java.math.BigDecimal unitPrice;
  private int quantity;
  public com.onlinestore.model.CartItem(java.lang.String, java.lang.String, java.math.BigDecimal, int);
  public void increaseQuantity(int);
  public void changeQuantity(int);
  public java.math.BigDecimal calculateLineTotal();
  public java.lang.String getProductId();
  public java.lang.String getProductName();
  public java.math.BigDecimal getUnitPrice();
  public int getQuantity();
}
```

### `com.onlinestore.model.Category`

```java
Compiled from "Category.java"
public class com.onlinestore.model.Category {
  private final java.lang.String id;
  private java.lang.String name;
  private final java.lang.String description;
  public com.onlinestore.model.Category(java.lang.String, java.lang.String, java.lang.String);
  public void rename(java.lang.String);
  public java.lang.String getId();
  public java.lang.String getName();
  public java.lang.String getDescription();
}
```

### `com.onlinestore.model.Order`

```java
Compiled from "Order.java"
public class com.onlinestore.model.Order {
  private final java.lang.String id;
  private final java.lang.String customerId;
  private final java.util.List<com.onlinestore.model.OrderItem> items;
  private final com.onlinestore.model.Address shippingAddress;
  private final java.math.BigDecimal totalAmount;
  private com.onlinestore.model.OrderStatus status;
  private final java.time.LocalDateTime createdAt;
  public com.onlinestore.model.Order(java.lang.String, java.lang.String, java.util.List<com.onlinestore.model.OrderItem>, com.onlinestore.model.Address);
  public java.math.BigDecimal calculateTotal();
  public void markPaid();
  public void markPaymentFailed();
  public boolean canRetryPayment();
  public java.lang.String getId();
  public java.lang.String getCustomerId();
  public java.util.List<com.onlinestore.model.OrderItem> getItems();
  public com.onlinestore.model.Address getShippingAddress();
  public java.math.BigDecimal getTotalAmount();
  public com.onlinestore.model.OrderStatus getStatus();
  public java.time.LocalDateTime getCreatedAt();
}
```

### `com.onlinestore.model.OrderItem`

```java
Compiled from "OrderItem.java"
public final class com.onlinestore.model.OrderItem {
  private final java.lang.String productId;
  private final java.lang.String productName;
  private final java.math.BigDecimal unitPrice;
  private final int quantity;
  public com.onlinestore.model.OrderItem(java.lang.String, java.lang.String, java.math.BigDecimal, int);
  public java.math.BigDecimal calculateLineTotal();
  public java.lang.String getProductId();
  public java.lang.String getProductName();
  public java.math.BigDecimal getUnitPrice();
  public int getQuantity();
  public boolean equals(java.lang.Object);
  public int hashCode();
}
```

### `com.onlinestore.model.OrderStatus`

```java
Compiled from "OrderStatus.java"
public final class com.onlinestore.model.OrderStatus extends java.lang.Enum<com.onlinestore.model.OrderStatus> {
  public static final com.onlinestore.model.OrderStatus PENDING_PAYMENT;
  public static final com.onlinestore.model.OrderStatus PAID;
  public static final com.onlinestore.model.OrderStatus PAYMENT_FAILED;
  private static final com.onlinestore.model.OrderStatus[] $VALUES;
  public static com.onlinestore.model.OrderStatus[] values();
  public static com.onlinestore.model.OrderStatus valueOf(java.lang.String);
  private com.onlinestore.model.OrderStatus();
  private static com.onlinestore.model.OrderStatus[] $values();
  static {};
}
```

### `com.onlinestore.model.PasswordResetToken`

```java
Compiled from "PasswordResetToken.java"
public class com.onlinestore.model.PasswordResetToken {
  private final java.lang.String token;
  private final java.lang.String userId;
  private final java.time.LocalDateTime expiresAt;
  private boolean used;
  public com.onlinestore.model.PasswordResetToken(java.lang.String, java.lang.String, java.time.LocalDateTime);
  public boolean isValid(java.time.LocalDateTime);
  public void markUsed();
  public java.lang.String getToken();
  public java.lang.String getUserId();
  public java.time.LocalDateTime getExpiresAt();
  public boolean isUsed();
}
```

### `com.onlinestore.model.Payment`

```java
Compiled from "Payment.java"
public class com.onlinestore.model.Payment {
  private final java.lang.String id;
  private final java.lang.String orderId;
  private final java.math.BigDecimal amount;
  private com.onlinestore.model.PaymentStatus status;
  private java.lang.String gatewayReference;
  private final java.time.LocalDateTime createdAt;
  public com.onlinestore.model.Payment(java.lang.String, java.lang.String, java.math.BigDecimal);
  public void markSuccessful(java.lang.String);
  public void markFailed();
  public void markUnverified();
  private void requirePending();
  public java.lang.String getId();
  public java.lang.String getOrderId();
  public java.math.BigDecimal getAmount();
  public com.onlinestore.model.PaymentStatus getStatus();
  public java.lang.String getGatewayReference();
  public java.time.LocalDateTime getCreatedAt();
}
```

### `com.onlinestore.model.PaymentResult`

```java
Compiled from "PaymentResult.java"
public final class com.onlinestore.model.PaymentResult {
  private final java.lang.String paymentId;
  private final boolean verified;
  private final java.lang.String gatewayReference;
  private final java.lang.String message;
  public com.onlinestore.model.PaymentResult(java.lang.String, boolean, java.lang.String, java.lang.String);
  public java.lang.String getPaymentId();
  public boolean isVerified();
  public java.lang.String getGatewayReference();
  public java.lang.String getMessage();
  public boolean equals(java.lang.Object);
  public int hashCode();
}
```

### `com.onlinestore.model.PaymentStatus`

```java
Compiled from "PaymentStatus.java"
public final class com.onlinestore.model.PaymentStatus extends java.lang.Enum<com.onlinestore.model.PaymentStatus> {
  public static final com.onlinestore.model.PaymentStatus PENDING;
  public static final com.onlinestore.model.PaymentStatus SUCCESS;
  public static final com.onlinestore.model.PaymentStatus FAILED;
  public static final com.onlinestore.model.PaymentStatus UNVERIFIED;
  private static final com.onlinestore.model.PaymentStatus[] $VALUES;
  public static com.onlinestore.model.PaymentStatus[] values();
  public static com.onlinestore.model.PaymentStatus valueOf(java.lang.String);
  private com.onlinestore.model.PaymentStatus();
  private static com.onlinestore.model.PaymentStatus[] $values();
  static {};
}
```

### `com.onlinestore.model.Product`

```java
Compiled from "Product.java"
public class com.onlinestore.model.Product {
  private final java.lang.String id;
  private java.lang.String name;
  private java.lang.String description;
  private java.math.BigDecimal price;
  private java.lang.String categoryId;
  private boolean active;
  private int stockQuantity;
  public com.onlinestore.model.Product(java.lang.String, java.lang.String, java.lang.String, java.math.BigDecimal, java.lang.String, int);
  public void updateDetails(java.lang.String, java.lang.String, java.math.BigDecimal, java.lang.String);
  public void deactivate();
  public void adjustStock(int);
  public boolean isAvailable(int);
  public java.lang.String getId();
  public java.lang.String getName();
  public java.lang.String getDescription();
  public java.math.BigDecimal getPrice();
  public java.lang.String getCategoryId();
  public boolean isActive();
  public int getStockQuantity();
}
```

### `com.onlinestore.model.ProductFilter`

```java
Compiled from "ProductFilter.java"
public final class com.onlinestore.model.ProductFilter {
  private final java.lang.String keyword;
  private final java.lang.String categoryId;
  private final java.math.BigDecimal minPrice;
  private final java.math.BigDecimal maxPrice;
  public com.onlinestore.model.ProductFilter(java.lang.String, java.lang.String, java.math.BigDecimal, java.math.BigDecimal);
  public boolean matches(com.onlinestore.model.Product);
  public java.lang.String getKeyword();
  public java.lang.String getCategoryId();
  public java.math.BigDecimal getMinPrice();
  public java.math.BigDecimal getMaxPrice();
  public boolean equals(java.lang.Object);
  public int hashCode();
}
```

### `com.onlinestore.model.Review`

```java
Compiled from "Review.java"
public class com.onlinestore.model.Review {
  private final java.lang.String id;
  private final java.lang.String productId;
  private final java.lang.String customerId;
  private final int rating;
  private final java.lang.String comment;
  private final java.time.LocalDateTime createdAt;
  public com.onlinestore.model.Review(java.lang.String, java.lang.String, java.lang.String, int, java.lang.String);
  public void validate();
  public java.lang.String getId();
  public java.lang.String getProductId();
  public java.lang.String getCustomerId();
  public int getRating();
  public java.lang.String getComment();
  public java.time.LocalDateTime getCreatedAt();
}
```

### `com.onlinestore.model.Session`

```java
Compiled from "Session.java"
public class com.onlinestore.model.Session {
  private final java.lang.String id;
  private final java.lang.String userId;
  private boolean active;
  private final java.time.LocalDateTime createdAt;
  public com.onlinestore.model.Session(java.lang.String, java.lang.String);
  public void invalidate();
  public boolean isActive();
  public java.lang.String getId();
  public java.lang.String getUserId();
  public java.time.LocalDateTime getCreatedAt();
}
```

### `com.onlinestore.model.ShoppingCart`

```java
Compiled from "ShoppingCart.java"
public class com.onlinestore.model.ShoppingCart {
  private final java.lang.String id;
  private final java.lang.String customerId;
  private final java.util.List<com.onlinestore.model.CartItem> items;
  public com.onlinestore.model.ShoppingCart(java.lang.String, java.lang.String);
  public void addProduct(com.onlinestore.model.Product, int);
  public void changeQuantity(java.lang.String, int);
  public void removeProduct(java.lang.String);
  public void clear();
  public java.math.BigDecimal calculateSubtotal();
  public boolean isEmpty();
  public java.util.List<com.onlinestore.model.CartItem> getItems();
  public java.lang.String getId();
  public java.lang.String getCustomerId();
  private com.onlinestore.model.CartItem findItem(java.lang.String);
  private static com.onlinestore.model.CartItem lambda$getItems$1(com.onlinestore.model.CartItem);
  private static boolean lambda$removeProduct$0(java.lang.String, com.onlinestore.model.CartItem);
}
```

### `com.onlinestore.model.User`

```java
Compiled from "User.java"
public class com.onlinestore.model.User {
  private final java.lang.String id;
  private java.lang.String fullName;
  private final java.lang.String email;
  private java.lang.String phone;
  private java.lang.String passwordHash;
  private final com.onlinestore.model.UserRole role;
  private boolean active;
  private final java.util.List<com.onlinestore.model.Address> addresses;
  public com.onlinestore.model.User(java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.lang.String, com.onlinestore.model.UserRole);
  private static boolean isBlank(java.lang.String);
  public void updateProfile(java.lang.String, java.lang.String);
  public void changePassword(java.lang.String);
  public void addAddress(com.onlinestore.model.Address);
  public void updateAddress(java.lang.String, com.onlinestore.model.Address);
  public void removeAddress(java.lang.String);
  public java.lang.String getId();
  public java.lang.String getFullName();
  public java.lang.String getEmail();
  public java.lang.String getPhone();
  public java.lang.String getPasswordHash();
  public com.onlinestore.model.UserRole getRole();
  public boolean isActive();
  public java.util.List<com.onlinestore.model.Address> getAddresses();
  private static boolean lambda$removeAddress$1(java.lang.String, com.onlinestore.model.Address);
  private static boolean lambda$addAddress$0(com.onlinestore.model.Address, com.onlinestore.model.Address);
}
```

### `com.onlinestore.model.UserRole`

```java
Compiled from "UserRole.java"
public final class com.onlinestore.model.UserRole extends java.lang.Enum<com.onlinestore.model.UserRole> {
  public static final com.onlinestore.model.UserRole CUSTOMER;
  public static final com.onlinestore.model.UserRole ADMIN;
  private static final com.onlinestore.model.UserRole[] $VALUES;
  public static com.onlinestore.model.UserRole[] values();
  public static com.onlinestore.model.UserRole valueOf(java.lang.String);
  private com.onlinestore.model.UserRole();
  private static com.onlinestore.model.UserRole[] $values();
  static {};
}
```

### `com.onlinestore.service.CartService`

```java
Compiled from "CartService.java"
public class com.onlinestore.service.CartService {
  private final java.util.Map<java.lang.String, com.onlinestore.model.ShoppingCart> carts;
  private final com.onlinestore.service.ProductService productService;
  private final com.onlinestore.service.UserService userService;
  public com.onlinestore.service.CartService(com.onlinestore.service.ProductService, com.onlinestore.service.UserService);
  public com.onlinestore.model.ShoppingCart getCart(java.lang.String);
  public void addProduct(java.lang.String, java.lang.String, int);
  public void changeQuantity(java.lang.String, java.lang.String, int);
  public void removeProduct(java.lang.String, java.lang.String);
  public void clearCart(java.lang.String);
  private static boolean lambda$changeQuantity$1(java.lang.String, com.onlinestore.model.CartItem);
  private static com.onlinestore.model.ShoppingCart lambda$getCart$0(java.lang.String);
}
```

### `com.onlinestore.service.OrderService`

```java
Compiled from "OrderService.java"
public class com.onlinestore.service.OrderService {
  private final java.util.Map<java.lang.String, com.onlinestore.model.Order> orders;
  private final com.onlinestore.service.CartService cartService;
  private final com.onlinestore.service.ProductService productService;
  private final com.onlinestore.service.UserService userService;
  public com.onlinestore.service.OrderService(com.onlinestore.service.CartService, com.onlinestore.service.ProductService, com.onlinestore.service.UserService);
  public com.onlinestore.model.Order prepareOrder(java.lang.String, java.lang.String);
  public java.util.List<com.onlinestore.model.Order> getCustomerOrders(java.lang.String);
  public com.onlinestore.model.Order getOrderForCustomer(java.lang.String, java.lang.String);
  public java.util.List<com.onlinestore.model.Order> getAllOrders(java.lang.String);
  public java.util.List<com.onlinestore.model.Order> filterOrdersByStatus(java.lang.String, com.onlinestore.model.OrderStatus);
  com.onlinestore.model.Order findOrderForPayment(java.lang.String);
  public com.onlinestore.model.Order getOrderForAdmin(java.lang.String, java.lang.String);
  private static boolean lambda$filterOrdersByStatus$3(com.onlinestore.model.OrderStatus, com.onlinestore.model.Order);
  private static boolean lambda$getCustomerOrders$2(java.lang.String, com.onlinestore.model.Order);
  private static java.lang.IllegalArgumentException lambda$prepareOrder$1();
  private static boolean lambda$prepareOrder$0(java.lang.String, com.onlinestore.model.Address);
}
```

### `com.onlinestore.service.PaymentGateway`

```java
Compiled from "PaymentGateway.java"
public interface com.onlinestore.service.PaymentGateway {
  public abstract com.onlinestore.model.PaymentResult requestPayment(com.onlinestore.model.Payment);
  public abstract boolean verifyPayment(com.onlinestore.model.Payment, com.onlinestore.model.PaymentResult);
}
```

### `com.onlinestore.service.PaymentService`

```java
Compiled from "PaymentService.java"
public class com.onlinestore.service.PaymentService {
  private final java.util.Map<java.lang.String, com.onlinestore.model.Payment> payments;
  private final com.onlinestore.service.OrderService orderService;
  private final com.onlinestore.service.PaymentGateway gateway;
  public com.onlinestore.service.PaymentService(com.onlinestore.service.OrderService, com.onlinestore.service.PaymentGateway);
  public com.onlinestore.model.Payment startPayment(java.lang.String, java.lang.String);
  public void confirmPayment(java.lang.String, com.onlinestore.model.PaymentResult);
  public com.onlinestore.model.Payment retryPayment(java.lang.String, java.lang.String);
  public void setSimulationOutcome(java.lang.String);
  public com.onlinestore.model.Payment getPayment(java.lang.String);
  private static boolean lambda$startPayment$0(java.lang.String, com.onlinestore.model.Payment);
}
```

### `com.onlinestore.service.ProductService`

```java
Compiled from "ProductService.java"
public class com.onlinestore.service.ProductService {
  private final java.util.Map<java.lang.String, com.onlinestore.model.Product> products;
  private final java.util.Map<java.lang.String, com.onlinestore.model.Category> categories;
  private final com.onlinestore.service.UserService userService;
  public com.onlinestore.service.ProductService(com.onlinestore.service.UserService, java.util.List<com.onlinestore.model.Category>, java.util.List<com.onlinestore.model.Product>);
  public java.util.List<com.onlinestore.model.Product> searchProducts(com.onlinestore.model.ProductFilter);
  public java.util.List<com.onlinestore.model.Product> getProductsByCategory(java.lang.String);
  public com.onlinestore.model.Product getProduct(java.lang.String);
  public com.onlinestore.model.Product createProduct(java.lang.String, com.onlinestore.model.Product);
  public void updateProduct(java.lang.String, java.lang.String, java.lang.String, java.lang.String, java.math.BigDecimal, java.lang.String);
  public void deactivateProduct(java.lang.String, java.lang.String);
  public void updateStock(java.lang.String, java.lang.String, int);
  public java.util.List<com.onlinestore.model.Category> getCategories();
}
```

### `com.onlinestore.service.ReviewService`

```java
Compiled from "ReviewService.java"
public class com.onlinestore.service.ReviewService {
  private final java.util.Map<java.lang.String, com.onlinestore.model.Review> reviews;
  private final com.onlinestore.service.OrderService orderService;
  public com.onlinestore.service.ReviewService(com.onlinestore.service.OrderService);
  public com.onlinestore.model.Review addReview(java.lang.String, java.lang.String, int, java.lang.String);
  public java.util.List<com.onlinestore.model.Review> getProductReviews(java.lang.String);
  private static boolean lambda$getProductReviews$3(java.lang.String, com.onlinestore.model.Review);
  private static boolean lambda$addReview$2(java.lang.String, com.onlinestore.model.OrderItem);
  private static java.util.stream.Stream lambda$addReview$1(com.onlinestore.model.Order);
  private static boolean lambda$addReview$0(com.onlinestore.model.Order);
}
```

### `com.onlinestore.service.SimulatedPaymentGateway`

```java
Compiled from "SimulatedPaymentGateway.java"
public class com.onlinestore.service.SimulatedPaymentGateway implements com.onlinestore.service.PaymentGateway {
  private final java.util.Map<java.lang.String, java.lang.String> issuedReferences;
  private java.lang.String nextOutcome;
  public com.onlinestore.service.SimulatedPaymentGateway();
  public void setNextOutcome(java.lang.String);
  public com.onlinestore.model.PaymentResult requestPayment(com.onlinestore.model.Payment);
  public boolean verifyPayment(com.onlinestore.model.Payment, com.onlinestore.model.PaymentResult);
}
```

### `com.onlinestore.service.UserService`

```java
Compiled from "UserService.java"
public class com.onlinestore.service.UserService {
  private final java.util.Map<java.lang.String, com.onlinestore.model.User> users;
  private final java.util.Map<java.lang.String, com.onlinestore.model.Session> sessions;
  private final java.util.Map<java.lang.String, com.onlinestore.model.PasswordResetToken> resetTokens;
  private static final java.security.SecureRandom RANDOM;
  private static final int HASH_ITERATIONS;
  public com.onlinestore.service.UserService(com.onlinestore.model.User);
  public com.onlinestore.model.User register(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
  public com.onlinestore.model.Session login(java.lang.String, java.lang.String);
  public void logout(java.lang.String);
  public java.lang.String requestPasswordReset(java.lang.String);
  public void resetPassword(java.lang.String, java.lang.String);
  public com.onlinestore.model.User getProfile(java.lang.String);
  public void updateProfile(java.lang.String, java.lang.String, java.lang.String);
  public void addAddress(java.lang.String, com.onlinestore.model.Address);
  public void updateAddress(java.lang.String, java.lang.String, com.onlinestore.model.Address);
  public void removeAddress(java.lang.String, java.lang.String);
  public com.onlinestore.model.User requireAdmin(java.lang.String);
  public com.onlinestore.model.User requireCustomer(java.lang.String);
  private com.onlinestore.model.User requireActiveUser(java.lang.String);
  private com.onlinestore.model.User findByIdentifier(java.lang.String);
  private static void validateEmail(java.lang.String);
  private static void validatePhone(java.lang.String);
  private static void validatePassword(java.lang.String);
  public static java.lang.String hashPassword(java.lang.String);
  private static boolean verifyPassword(java.lang.String, java.lang.String);
  private static byte[] deriveKey(java.lang.String, byte[], int);
  private static boolean lambda$findByIdentifier$1(java.lang.String, com.onlinestore.model.User);
  private static boolean lambda$requireActiveUser$0(java.lang.String, com.onlinestore.model.Session);
  static {};
}
```

## توضیح تکمیلی

- متدهای اصلی عملیات که در مدل آمده‌اند، با همان نام، نوع پارامتر و خروجی پیاده‌سازی شده‌اند.
- برای ساخت نمونه‌ها، متدهای constructor و getter و اعتبارسنجی خصوصی اضافه شده‌اند؛ فهرست کامل آن‌ها در امضاهای بالا آمده است.
- `UserService.requireCustomer(...)` برای بررسی نشست فعال و نقش مشتری بین سرویس‌ها استفاده می‌شود.
- `OrderService.findOrderForPayment(...)` متد داخلی package-private برای دسترسی پرداخت به سفارش در همان لایه است.
- `Payment.markUnverified()` وضعیت تأییدنشده را از شکست معمولی جدا نگه می‌دارد.
- `PaymentService.setSimulationOutcome(...)` تنها برای انتخاب حالت شبیه‌سازی در CLI است.
- `ProductService.getCategories()` دسته‌بندی‌های از پیش تعریف‌شده را برای منوی جست‌وجو نمایش می‌دهد.
- `SimulatedPaymentGateway` شناسه تراکنش معتبر صادرشده را هنگام تأیید با درخواست اولیه مقایسه می‌کند.
- `ShoppingCart.getItems()` کپی ردیف‌ها را برمی‌گرداند تا بیرون از سبد، تعدادها تغییر نکنند.

## پوشش روایت‌های دامنه

## ۵. نگاشت ۳۱ روایت مستقل به عملیات طراحی
در این جدول، هر روایت دامنه را به متد یا متدهایی که آن را اجرا می‌کنند وصل کرده‌ام. بعضی روایت‌ها حالت‌های متفاوت یک عملیات، مثل ورود موفق و ناموفق، هستند.
| DS | روایت | متدهای مسئول |
|---|---|---|
| DS-01 | ایجاد حساب کاربری | `UserService.register` |
| DS-02 | ورود موفق | `UserService.login` |
| DS-03 | ورود ناموفق | `UserService.login` |
| DS-04 | خروج از حساب | `UserService.logout` |
| DS-05 | بازیابی رمز عبور | `UserService.requestPasswordReset / resetPassword` |
| DS-06 | بررسی و اصلاح پروفایل | `UserService.getProfile / updateProfile` |
| DS-07 | افزودن آدرس | `UserService.addAddress` |
| DS-08 | ویرایش آدرس | `UserService.updateAddress` |
| DS-09 | حذف آدرس | `UserService.removeAddress` |
| DS-10 | جستجو و پالایش محصول | `ProductService.searchProducts` |
| DS-11 | جستجوی بدون نتیجه | `ProductService.searchProducts` |
| DS-12 | مرور دسته و انتخاب محصول | `ProductService.getProductsByCategory` |
| DS-13 | دسته‌بندی بدون محصول | `ProductService.getProductsByCategory` |
| DS-14 | جزئیات و نظرات محصول | `ProductService.getProduct / ReviewService.getProductReviews` |
| DS-15 | افزودن محصول جدید به سبد | `CartService.addProduct` |
| DS-16 | افزودن دوباره محصول موجود | `CartService.addProduct` |
| DS-17 | تغییر تعداد سبد | `CartService.changeQuantity` |
| DS-18 | حذف محصول از سبد | `CartService.removeProduct` |
| DS-19 | خالی کردن سبد | `CartService.clearCart` |
| DS-20 | آماده‌سازی سفارش | `OrderService.prepareOrder` |
| DS-21 | پرداخت موفق | `PaymentService.startPayment / confirmPayment` |
| DS-22 | پرداخت ناموفق | `PaymentService.confirmPayment` |
| DS-23 | پرداخت مجدد | `PaymentService.retryPayment` |
| DS-24 | رد پرداخت تأییدنشده | `PaymentService.confirmPayment` |
| DS-25 | تاریخچه و جزئیات سفارش | `OrderService.getCustomerOrders / getOrderForCustomer` |
| DS-26 | بررسی و اصلاح موجودی | `ProductService.updateStock` |
| DS-27 | ثبت نظر و امتیاز | `ReviewService.addReview` |
| DS-28 | ایجاد محصول | `ProductService.createProduct` |
| DS-29 | ویرایش محصول | `ProductService.updateProduct` |
| DS-30 | غیرفعال‌کردن محصول | `ProductService.deactivateProduct` |
| DS-31 | مدیریت و پالایش سفارش‌ها | `OrderService.getAllOrders / filterOrdersByStatus / getOrderForAdmin` |



## روش بررسی

فایل `SmokeTest.java` رفتارهای ورود، ثبت‌نام، فیلتر محصول، سبد، آماده‌سازی سفارش، پرداخت موفق و ناموفق، تأیید درگاه، دسترسی مدیر، حفظ مقدار آدرس و قیمت، ثبت نظر و بازیابی رمز عبور را بررسی می‌کند.

```bash
java -ea -cp target/classes:target/test-classes com.onlinestore.SmokeTest
```
