package org.zgo.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.zgo.common.constants.payment.PaymentStatus;

import java.time.Instant;

/**
 * Entidad JPA para Payment
 * Clean Architecture: Entity Layer
 */
@Entity
@Table(name = "payment", indexes = {
        @Index(name = "idx_booking_code", columnList = "booking_code"),
        @Index(name = "idx_status", columnList = "status")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_code", nullable = false, unique = true)
    private String bookingCode;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "amount", nullable = false)
    private Long amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    /**
     * Factory method: Creates a pending payment
     */
    public static Payment createPending(String bookingCode, String userId, long amount) {
        return Payment.builder()
                .bookingCode(bookingCode)
                .userId(userId)
                .amount(amount)
                .status(PaymentStatus.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    /**
     * Domain method: Approve this payment
     */
    public void approve(String transactionId) {
        ensurePending();
        this.status = PaymentStatus.APPROVED;
        this.transactionId = transactionId;
        this.failureReason = null;
        touch();
    }

    /**
     * Domain method: Fail this payment
     */
    public void fail(String reason) {
        ensurePending();
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason;
        touch();
    }

    /**
     * Domain method: Refund this payment
     */
    public void refund() {
        if (!isApproved()) {
            throw new IllegalStateException("Cannot refund payment that is not approved");
        }
        this.status = PaymentStatus.REFUNDED;
        touch();
    }

    /**
     * Check if payment is pending
     */
    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }

    /**
     * Check if payment is approved
     */
    public boolean isApproved() {
        return status == PaymentStatus.APPROVED;
    }

    /**
     * Check if payment failed
     */
    public boolean isFailed() {
        return status == PaymentStatus.FAILED;
    }

    private void ensurePending() {
        if (!isPending()) {
            throw new IllegalStateException(
                    String.format("Invalid operation: payment is not pending (current status: %s)", status)
            );
        }
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
