package com.khanhd1nh.cart.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

public class CartItem implements Serializable {

    private UUID productId;
    private String productNameSnapshot;
    private BigDecimal priceSnapshot;
    private String currency = "USD";
    private int quantity;

    public CartItem() {
    }

    public CartItem(UUID productId, String productNameSnapshot, BigDecimal priceSnapshot, String currency, int quantity) {
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot;
        this.priceSnapshot = priceSnapshot;
        this.currency = currency;
        this.quantity = quantity;
    }

    public BigDecimal getLineTotal() {
        if (priceSnapshot == null) return BigDecimal.ZERO;
        return priceSnapshot.multiply(BigDecimal.valueOf(quantity));
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public String getProductNameSnapshot() {
        return productNameSnapshot;
    }

    public void setProductNameSnapshot(String productNameSnapshot) {
        this.productNameSnapshot = productNameSnapshot;
    }

    public BigDecimal getPriceSnapshot() {
        return priceSnapshot;
    }

    public void setPriceSnapshot(BigDecimal priceSnapshot) {
        this.priceSnapshot = priceSnapshot;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
