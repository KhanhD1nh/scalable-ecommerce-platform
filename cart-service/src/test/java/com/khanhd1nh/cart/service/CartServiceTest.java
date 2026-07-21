package com.khanhd1nh.cart.service;

import com.khanhd1nh.cart.domain.Cart;
import com.khanhd1nh.cart.dto.AddToCartRequest;
import com.khanhd1nh.cart.dto.UpdateCartItemRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private RedisTemplate<String, Cart> redisTemplate;

    @Mock
    private ValueOperations<String, Cart> valueOperations;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        cartService = new CartService(redisTemplate);
    }

    @Test
    void addToCart_NewItem_Success() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        AddToCartRequest request = new AddToCartRequest(productId, "Keyboard", new BigDecimal("99.99"), 2);

        when(valueOperations.get("cart:" + userId)).thenReturn(null);

        Cart cart = cartService.addToCart(userId, request);

        assertThat(cart).isNotNull();
        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getProductNameSnapshot()).isEqualTo("Keyboard");
        assertThat(cart.getTotalAmount()).isEqualTo(new BigDecimal("199.98"));
    }

    @Test
    void removeFromCart_Success() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Cart existingCart = new Cart(userId);
        AddToCartRequest request = new AddToCartRequest(productId, "Keyboard", new BigDecimal("99.99"), 1);

        when(valueOperations.get("cart:" + userId)).thenReturn(existingCart);

        cartService.addToCart(userId, request);
        Cart cartAfterRemove = cartService.removeFromCart(userId, productId);

        assertThat(cartAfterRemove.getItems()).isEmpty();
    }
}
