package org.zgo.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.zgo.common.constants.seat.SeatStatus;

import java.time.Instant;

/**
 * Entidad JPA para SeatInventory
 * Clean Architecture: Entity Layer
 */
@Entity
@Table(name = "seat_inventory", indexes = {
        @Index(name = "idx_show_id", columnList = "show_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_booking_code", columnList = "booking_code")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class SeatInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "show_id", nullable = false)
    private String showId;

    @Column(name = "seat_id", nullable = false)
    private String seatId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SeatStatus status;

    @Column(name = "booking_code")
    private String bookingCode;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    /**
     * Factory method: Creates a new available seat
     */
    public static SeatInventory createAvailableSeat(String showId, String seatId) {
        return SeatInventory.builder()
                .showId(showId)
                .seatId(seatId)
                .status(SeatStatus.AVAILABLE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    /**
     * Domain method: Reserve this seat for a booking
     */
    public void reserve(String bookingCode, String userId) {
        ensureAvailable();
        this.status = SeatStatus.RESERVED;
        this.bookingCode = bookingCode;
        this.userId = userId;
        touch();
    }

    /**
     * Domain method: Release this seat (make it available again)
     */
    public void release() {
        this.status = SeatStatus.AVAILABLE;
        this.bookingCode = null;
        this.userId = null;
        touch();
    }

    /**
     * Domain method: Reject this seat (seat cannot be reserved)
     */
    public void reject() {
        this.status = SeatStatus.REJECTED;
        touch();
    }

    /**
     * Check if seat is available for reservation
     */
    public boolean isAvailable() {
        return status == SeatStatus.AVAILABLE;
    }

    /**
     * Check if seat is reserved
     */
    public boolean isReserved() {
        return status == SeatStatus.RESERVED;
    }

    private void ensureAvailable() {
        if (!isAvailable()) {
            throw new IllegalStateException(
                    String.format("Seat %s in show %s is not available (current status: %s)",
                            seatId, showId, status)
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
