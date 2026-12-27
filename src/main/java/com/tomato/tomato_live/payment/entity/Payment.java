package com.tomato.tomato_live.payment.entity;

import java.math.BigDecimal;
import java.util.UUID;
import java.time.OffsetDateTime;

import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.payment.enums.PaymentStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;
    
    @Column(name = "payment_token_id", unique = true)
    private String paymentTokenId;

    @Column(name = "payment_token_expires_at")
    private OffsetDateTime paymentTokenExpiresAt;

    @Column(name = "payment_token_used", nullable = false)
    private boolean paymentTokenUsed = false;

    @Column(name = "provider_reference")
    private String providerReference;

    @Column(name = "webhook_event_id", unique = true)
    private String webhookEventId;

    @Column(name = "paid_at")
    private OffsetDateTime paidAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getProviderReference() {
        return providerReference;
    }

    public void setProviderReference(String providerReference) {
        this.providerReference = providerReference;
    }

    public String getWebhookEventId() {
        return webhookEventId;
    }

    public void setWebhookEventId(String webhookEventId) {
        this.webhookEventId = webhookEventId;
    }

    public OffsetDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(OffsetDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
    public String getPaymentTokenId() {
        return paymentTokenId;
    }

    public void setPaymentTokenId(String paymentTokenId) {
        this.paymentTokenId = paymentTokenId;
    }

    public OffsetDateTime getPaymentTokenExpiresAt() {
        return paymentTokenExpiresAt;
    }

    public void setPaymentTokenExpiresAt(OffsetDateTime paymentTokenExpiresAt) {
        this.paymentTokenExpiresAt = paymentTokenExpiresAt;
    }

    public boolean isPaymentTokenUsed() {
        return paymentTokenUsed;
    }

    public void setPaymentTokenUsed(boolean paymentTokenUsed) {
        this.paymentTokenUsed = paymentTokenUsed;
    }
}