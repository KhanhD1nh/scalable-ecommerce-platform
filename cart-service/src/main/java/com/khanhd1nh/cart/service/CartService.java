package com.khanhd1nh.cart.service;

import com.khanhd1nh.cart.domain.Cart;
import com.khanhd1nh.cart.domain.CartItem;
import com.khanhd1nh.cart.dto.AddToCartRequest;
import com.khanhd1nh.cart.dto.UpdateCartItemRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CartService {

    private static final String CART_KEY_PREFIX = "cart:";
    private static final long CART_TTL_DAYS = 30;

    private final RedisTemplate<String, Cart> redisTemplate;

    public CartService(RedisTemplate<String, Cart> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Cart getCart(UUID userId) {
        String key = getCartKey(userId);
        Cart cart = redisTemplate.opsForValue().get(key);
        if (cart == null) {
            cart = new Cart(userId);
        }
        return cart;
    }

    public Cart addToCart(UUID userId, AddToCartRequest request) {
        Cart cart = getCart(userId);

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            item.setPriceSnapshot(request.getPriceSnapshot());
            item.setProductNameSnapshot(request.getProductNameSnapshot());
        } else {
            CartItem newItem = new CartItem(
                    request.getProductId(),
                    request.getProductNameSnapshot(),
                    request.getPriceSnapshot(),
                    request.getCurrency(),
                    request.getQuantity()
            );
            cart.getItems().add(newItem);
        }

        cart.setUpdatedAt(Instant.now());
        saveCart(cart);
        return cart;
    }

    public Cart updateCartItem(UUID userId, UpdateCartItemRequest request) {
        Cart cart = getCart(userId);

        if (request.getQuantity() <= 0) {
            return removeFromCart(userId, request.getProductId());
        }

        cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst()
                .ifPresent(item -> item.setQuantity(request.getQuantity()));

        cart.setUpdatedAt(Instant.now());
        saveCart(cart);
        return cart;
    }

    public Cart removeFromCart(UUID userId, UUID productId) {
        Cart cart = getCart(userId);
        cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        cart.setUpdatedAt(Instant.now());
        saveCart(cart);
        return cart;
    }

    public void clearCart(UUID userId) {
        String key = getCartKey(userId);
        redisTemplate.delete(key);
    }

    private void saveCart(Cart cart) {
        String key = getCartKey(cart.getUserId());
        redisTemplate.opsForValue().set(key, cart, CART_TTL_DAYS, TimeUnit.DAYS);
    }

    private String getCartKey(UUID userId) {
        return CART_KEY_PREFIX + userId.toString();
    }
}
