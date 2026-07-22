package com.khanhd1nh.payment.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Pure Java Payment domain object — no @Entity annotations.
 */
public class Payment {

    private final UUID id;
    private final UUID orderId;
    private PaymentStatus status;
    private final BigDecimal amount;
    private String currency;
    private String provider;
    private String providerTransactionId;
    private final String idempotencyKey;
    private String failureReason;
    private final Instant createdAt;
    private Instant updatedAt;

    private Payment(UUID id, UUID orderId, PaymentStatus status, BigDecimal amount,
                    String currency, String provider, String providerTransactionId,
                    String idempotencyKey, String failureReason, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.status = status;
        this.amount = amount;
        this.currency = currency;
        this.provider = provider;
        this.providerTransactionId = providerTransactionId;
        this.idempotencyKey = idempotencyKey;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Payment create(UUID orderId, BigDecimal amount, String currency, String provider, String idempotencyKey) {
        return new Payment(
                UUID.randomUUID(),
                orderId,
                PaymentStatus.PENDING,
                amount,
                currency != null ? currency : "USD",
                provider != null ? provider : "MOCK",
                null,
                idempotencyKey,
                null,
                Instant.now(),
                Instant.now()
        );
    }

    public static Payment reconstitute(UUID id, UUID orderId, PaymentStatus status, BigDecimal amount,
                                        String currency, String provider, String providerTransactionId,
                                        String idempotencyKey, String failureReason, Instant createdAt, Instant updatedAt) {
        return new Payment(id, orderId, status, amount, currency, provider, providerTransactionId, idempotencyKey, failureReason, createdAt, updatedAt);
    }

    public void markSucceeded(String providerTransactionId) {
        this.status = PaymentStatus.SUCCEEDED;
        this.providerTransactionId = providerTransactionId;
        this.updatedAt = Instant.now();
    }

    public void markFailed(String failureReason) {
        this.status = PaymentStatus.FAILED;
        this.failureReason = failureReason;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public PaymentStatus getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getProvider() { return provider; }
    public String getProviderTransactionId() { return providerTransactionId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
