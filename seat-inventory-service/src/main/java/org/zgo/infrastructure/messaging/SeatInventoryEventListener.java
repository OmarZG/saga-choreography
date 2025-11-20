package org.zgo.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.zgo.application.port.SeatReservationUseCase;
import org.zgo.common.dto.SeatReservationRequestDTO;
import org.zgo.common.events.BookingCreatedEvent;
import org.zgo.common.events.PaymentFailedEvent;


@Component
@Slf4j
public class SeatInventoryEventListener {

  private final SeatReservationUseCase seatReservationUseCase;

  public SeatInventoryEventListener(SeatReservationUseCase seatReservationUseCase) {
    this.seatReservationUseCase = seatReservationUseCase;
  }

  /**
   * Escucha eventos de reserva creada (desde booking-service)
   */
  @KafkaListener(
      topics = "${kafka.topics.booking-created:booking.created}",
      groupId = "${kafka.group-id:seat-inventory-service-group}"
  )
  public void onBookingCreated(BookingCreatedEvent event) {
    log.info("[SeatInventoryListener] Received BookingCreatedEvent | BookingCode: {} | ShowId: {} | Seats: {}",
        event.getKey(), event.getShowId(), event.getSeatIds());

    try {
      validateEvent(event);

      SeatReservationRequestDTO request = mapToRequest(event);
      boolean success = seatReservationUseCase.reserveSeats(request, event.getAmount());

      if (!success) {
        log.warn("[SeatInventoryListener] Seat reservation failed for bookingCode: {}", event.getKey());
      }

    } catch (IllegalArgumentException validationEx) {
      log.error("[SeatInventoryListener] Invalid booking event received: {}", event, validationEx);

    } catch (Exception ex) {
      log.error("[SeatInventoryListener] Unexpected error processing event | BookingCode: {}",
          event.getKey(),
          ex
      );
    }
  }

  /**
   * Escucha eventos de pago fallido (desde payment-service)
   * Cuando el pago falla, liberamos los asientos reservados
   */
  @KafkaListener(
      topics = "${kafka.topics.payment-failed:payment.failed}",
      groupId = "${kafka.group-id:seat-inventory-service-group}"
  )
  public void onPaymentFailed(PaymentFailedEvent event) {
    log.warn("[SeatInventoryListener] Received PaymentFailedEvent | BookingCode: {} | Reason: {}",
        event.getBookingCode(), event.getReason());

    try {
      // Liberar asientos reservados cuando el pago falla
      seatReservationUseCase.releaseSeats(event.getBookingCode());
      log.info("[SeatInventoryListener] Released seats for failed payment | BookingCode: {}",
          event.getBookingCode());

    } catch (Exception ex) {
      log.error("[SeatInventoryListener] Error releasing seats for booking: {}",
          event.getBookingCode(), ex);
    }
  }

  private void validateEvent(BookingCreatedEvent event) {
    if (event == null || event.getKey() == null || event.getSeatIds() == null) {
      throw new IllegalArgumentException("Invalid BookingCreatedEvent payload: " + event);
    }
  }

  private SeatReservationRequestDTO mapToRequest(BookingCreatedEvent event) {
    return SeatReservationRequestDTO.builder()
        .bookingCode(event.getKey())
        .showId(event.getShowId())
        .userId(event.getUserId())
        .seatIds(event.getSeatIds())
        .build();
  }
}