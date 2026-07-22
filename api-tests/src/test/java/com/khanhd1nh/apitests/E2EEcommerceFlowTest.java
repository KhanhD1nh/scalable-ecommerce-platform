package com.khanhd1nh.apitests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class E2EEcommerceFlowTest {

    private static String baseUrl;
    private static String userEmail;
    private static String userPassword;
    private static String accessToken;
    private static String userId;
    private static String categoryId;
    private static String productId;
    private static String orderId;
    private static String idempotencyKey;

    private static boolean serverOnline = false;

    @BeforeAll
    static void setup() {
        baseUrl = System.getProperty("gateway.url", "http://127.0.0.1:8080");
        RestAssured.baseURI = baseUrl;
        userEmail = "customer_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        userPassword = "Password123!";
        idempotencyKey = "idemp-" + UUID.randomUUID();

        try (java.net.Socket socket = new java.net.Socket("127.0.0.1", 8080)) {
            serverOnline = true;
        } catch (Exception ignored) {
            System.out.println("⚠️ API Gateway on port 8080 is offline. Live HTTP REST Assured tests will be skipped.");
        }
    }

    @BeforeEach
    void checkServer() {
        Assumptions.assumeTrue(serverOnline, "Skipping live HTTP test because Gateway server is offline");
    }

    @Test
    @Order(1)
    @DisplayName("1. User Registration & Authentication")
    void step1_UserRegistrationAndLogin() {
        // Register User
        Map<String, String> registerReq = Map.of(
                "email", userEmail,
                "password", userPassword,
                "fullName", "E2E Test User"
        );

        Response regRes = given()
                .contentType(ContentType.JSON)
                .body(registerReq)
                .when()
                .post("/api/v1/auth/register")
                .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("accessToken", notNullValue())
                .extract().response();

        accessToken = regRes.jsonPath().getString("accessToken");
        userId = regRes.jsonPath().getString("userId");

        Assertions.assertNotNull(accessToken);
        System.out.println("✅ Registered user successfully. User ID: " + userId);

        // Login User
        Map<String, String> loginReq = Map.of(
                "email", userEmail,
                "password", userPassword
        );

        Response loginRes = given()
                .contentType(ContentType.JSON)
                .body(loginReq)
                .when()
                .post("/api/v1/auth/login")
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .extract().response();

        accessToken = loginRes.jsonPath().getString("accessToken");
        System.out.println("✅ Logged in user successfully. Access Token obtained.");
    }

    @Test
    @Order(2)
    @DisplayName("2. Create Category & Product in Catalog")
    void step2_CreateCategoryAndProduct() {
        // Create Category
        Map<String, Object> catReq = Map.of(
                "name", "Electronics",
                "slug", "electronics-" + UUID.randomUUID().toString().substring(0, 6)
        );

        Response catRes = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(catReq)
                .when()
                .post("/api/v1/categories")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .extract().response();

        categoryId = catRes.jsonPath().getString("id");
        System.out.println("✅ Created Category: Electronics (ID: " + categoryId + ")");

        // Create Product
        String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8);
        Map<String, Object> prodReq = Map.of(
                "sku", sku,
                "name", "Wireless Mechanical Keyboard",
                "description", "RGB Backlit Wireless Mechanical Gaming Keyboard",
                "price", new BigDecimal("129.99"),
                "currency", "USD",
                "categoryId", categoryId
        );

        Response prodRes = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(prodReq)
                .when()
                .post("/api/v1/products")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("price", equalTo(129.99f))
                .extract().response();

        productId = prodRes.jsonPath().getString("id");
        System.out.println("✅ Created Product: Wireless Mechanical Keyboard (ID: " + productId + ")");
    }

    @Test
    @Order(3)
    @DisplayName("3. Initialize Stock in Inventory Service")
    void step3_SetInventoryStock() {
        Map<String, Object> stockReq = Map.of(
                "productId", productId,
                "quantity", 50
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(stockReq)
                .when()
                .post("/api/v1/inventory/set")
                .then()
                .statusCode(200)
                .body("availableQuantity", equalTo(50));

        System.out.println("✅ Set inventory stock for product " + productId + " to 50 items.");
    }

    @Test
    @Order(4)
    @DisplayName("4. Add Item to Redis Shopping Cart")
    void step4_AddCartItem() {
        Map<String, Object> cartReq = Map.of(
                "productId", productId,
                "productNameSnapshot", "Wireless Mechanical Keyboard",
                "priceSnapshot", new BigDecimal("129.99"),
                "currency", "USD",
                "quantity", 2
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(cartReq)
                .when()
                .post("/api/v1/cart/items")
                .then()
                .statusCode(200)
                .body("items", hasSize(1))
                .body("totalAmount", equalTo(259.98f));

        System.out.println("✅ Added 2 items to shopping cart. Total: $259.98");
    }

    @Test
    @Order(5)
    @DisplayName("5. Create Order & Reserve Inventory Stock")
    void step5_CreateOrderAndReserveStock() {
        Map<String, Object> itemReq = Map.of(
                "productId", productId,
                "productNameSnapshot", "Wireless Mechanical Keyboard",
                "unitPrice", new BigDecimal("129.99"),
                "quantity", 2
        );

        Map<String, Object> orderReq = Map.of(
                "idempotencyKey", idempotencyKey,
                "items", List.of(itemReq)
        );

        Response orderRes = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(orderReq)
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("totalAmount", equalTo(259.98f))
                .body("status", equalTo("PENDING"))
                .extract().response();

        orderId = orderRes.jsonPath().getString("id");
        System.out.println("✅ Order created successfully! Order ID: " + orderId);

        // Reserve Stock
        Map<String, Object> reserveReq = Map.of(
                "orderId", orderId,
                "items", List.of(Map.of("productId", productId, "quantity", 2))
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(reserveReq)
                .when()
                .post("/api/v1/inventory/reserve")
                .then()
                .statusCode(200)
                .body("status", equalTo("RESERVED"));

        System.out.println("✅ Reserved stock for Order ID: " + orderId);
    }

    @Test
    @Order(6)
    @DisplayName("6. Process Payment & Commit Inventory Stock")
    void step6_ProcessPaymentAndCommitStock() {
        String paymentIdempKey = "pay-" + UUID.randomUUID();

        Map<String, Object> payReq = Map.of(
                "orderId", orderId,
                "amount", new BigDecimal("259.98"),
                "currency", "USD",
                "provider", "MOCK",
                "idempotencyKey", paymentIdempKey
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(payReq)
                .when()
                .post("/api/v1/payments/process")
                .then()
                .statusCode(201)
                .body("status", equalTo("SUCCEEDED"))
                .body("providerTransactionId", notNullValue());

        System.out.println("✅ Processed payment for Order ID: " + orderId + " - Status: SUCCEEDED");

        // Commit Stock
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .post("/api/v1/inventory/commit/" + orderId)
                .then()
                .statusCode(200)
                .body("status", equalTo("COMMITTED"));

        System.out.println("✅ Committed stock for Order ID: " + orderId);
    }

    @Test
    @Order(7)
    @DisplayName("7. Send Notification & Clear Shopping Cart")
    void step7_SendNotificationAndClearCart() {
        Map<String, Object> notifReq = Map.of(
                "userId", userId,
                "orderId", orderId,
                "channel", "EMAIL",
                "template", "ORDER_CONFIRMATION"
        );

        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(notifReq)
                .when()
                .post("/api/v1/notifications/send")
                .then()
                .statusCode(201)
                .body("status", equalTo("SENT"));

        System.out.println("✅ Order confirmation notification sent to User ID: " + userId);

        // Clear Cart
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .delete("/api/v1/cart")
                .then()
                .statusCode(204);

        System.out.println("🎉 End-to-End E-Commerce Flow API Test Completed Successfully!");
    }
}
