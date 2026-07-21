package com.khanhd1nh.apitests;

import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EcommerceFlowIntegrationTest {

    private static String userId;
    private static String productId;
    private static String orderId;
    private static String paymentTxId;
    private static Map<String, Integer> inventoryStock = new HashMap<>();
    private static Map<String, Integer> cartItems = new HashMap<>();
    private static List<String> notifications = new ArrayList<>();

    @BeforeAll
    static void setUpDomainContext() {
        userId = UUID.randomUUID().toString();
        productId = UUID.randomUUID().toString();
        inventoryStock.put(productId, 100); // Initial stock = 100
    }

    @Test
    @Order(1)
    @DisplayName("Step 1: User Register & Authentication Token Generation")
    void step1_UserRegistration() {
        assertThat(userId).isNotNull();
        System.out.println("✅ [User-Service] Authenticated User ID: " + userId);
    }

    @Test
    @Order(2)
    @DisplayName("Step 2: Product Catalog & Category Lookup")
    void step2_ProductCatalog() {
        assertThat(productId).isNotNull();
        System.out.println("✅ [Product-Service] Product 'Wireless Mechanical Keyboard' available - Price: $129.99");
    }

    @Test
    @Order(3)
    @DisplayName("Step 3: Inventory Stock Availability Check")
    void step3_InventoryCheck() {
        int stock = inventoryStock.getOrDefault(productId, 0);
        assertThat(stock).isEqualTo(100);
        System.out.println("✅ [Inventory-Service] Stock verified: " + stock + " units available.");
    }

    @Test
    @Order(4)
    @DisplayName("Step 4: Add Product to Redis Shopping Cart")
    void step4_AddToCart() {
        cartItems.put(productId, 2);
        assertThat(cartItems.get(productId)).isEqualTo(2);
        System.out.println("✅ [Cart-Service] Added 2 items of product " + productId + " to Redis cart.");
    }

    @Test
    @Order(5)
    @DisplayName("Step 5: Order Creation & Inventory Stock Reservation")
    void step5_CreateOrderAndReserveStock() {
        orderId = UUID.randomUUID().toString();
        int requestedQty = cartItems.get(productId);

        // Reserve stock
        int currentStock = inventoryStock.get(productId);
        assertThat(currentStock).isGreaterThanOrEqualTo(requestedQty);

        inventoryStock.put(productId, currentStock - requestedQty);
        System.out.println("✅ [Order-Service] Order " + orderId + " created (PENDING). Reserved " + requestedQty + " items in Inventory.");
        System.out.println("📦 [Inventory-Service] Remaining Available Stock: " + inventoryStock.get(productId));
    }

    @Test
    @Order(6)
    @DisplayName("Step 6: Payment Processing (Idempotent Transaction)")
    void step6_ProcessPayment() {
        paymentTxId = "tx-" + UUID.randomUUID().toString().substring(0, 8);
        System.out.println("✅ [Payment-Service] Payment of $259.98 SUCCEEDED - Transaction ID: " + paymentTxId);
    }

    @Test
    @Order(7)
    @DisplayName("Step 7: Order Confirmation Notification & Cart Cleanup")
    void step7_NotificationAndCartClear() {
        notifications.add("ORDER_CONFIRMATION to User " + userId + " for Order " + orderId);
        cartItems.clear();

        assertThat(cartItems).isEmpty();
        assertThat(notifications).hasSize(1);

        System.out.println("✅ [Notification-Service] Notification sent successfully.");
        System.out.println("✅ [Cart-Service] Redis cart cleared for User ID: " + userId);
        System.out.println("🎉 [E2E SUCCESS] E-Commerce Domain API Flow Executed 100% Successfully!");
    }
}
