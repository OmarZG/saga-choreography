package org.zgo.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.zgo.common.constants.booking.BookingStatus;
import org.zgo.common.events.BookingCreatedEvent;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "booking")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder(access = AccessLevel.PRIVATE)
public class Booking {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "booking_code", unique = true, nullable = false)
  private String bookingCode;

  @Column(name = "show_id", nullable = false)
  private String showId;

  @ElementCollection
  @CollectionTable(name = "booking_seats", joinColumns = @JoinColumn(name = "booking_id"))
  @Column(name = "seat_id")
  private List<String> seatIds;

  @Column(name = "user_id", nullable = false)
  private String userId;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private BookingStatus status;

  @Column(name = "amount", nullable = false)
  private Long amount;

  @Column(name = "reason")
  private String reason;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @Column(name = "updated_at")
  private Instant updatedAt;

  public static Booking create(String code, String showId, List<String> seatIds,
                               String userId, Long amount) {

    return Booking.builder()
        .bookingCode(code)
        .showId(showId)
        .seatIds(seatIds)
        .userId(userId)
        .amount(amount)
        .status(BookingStatus.PENDING)
        .createdAt(Instant.now())
        .updatedAt(Instant.now())
        .build();
  }

  public void confirm() {
    ensurePending();
    this.status = BookingStatus.CONFIRMED;
    this.reason = null;
    touch();
  }

  public void cancel(String reason) {
    ensurePending();
    this.status = BookingStatus.CANCELLED;
    this.reason = reason;
    touch();
  }

  public void fail(String reason) {
    ensurePending();
    this.status = BookingStatus.FAILED;
    this.reason = reason;
    touch();
  }

  private void ensurePending() {
    if (status != BookingStatus.PENDING) {
      throw new IllegalStateException(
          "Invalid operation: booking already " + status
      );
    }
  }

  private void touch() {
    this.updatedAt = Instant.now();
  }

  public BookingCreatedEvent toEvent() {
    return new BookingCreatedEvent(
        bookingCode, userId, showId, seatIds, amount
    );
  }
}