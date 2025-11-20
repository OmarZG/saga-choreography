package org.zgo.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.zgo.application.service.PaymentService;
import org.zgo.common.dto.PaymentRequestDTO;
import org.zgo.common.events.SeatReservedEvent;

/**
 * Consumidor de eventos para Payment Service
 * Clean Architecture: Infrastructure Layer
 */
@Component
@Slf4j
public class PaymentEventListener {

  private final PaymentService paymentService;

  public PaymentEventListener(PaymentService paymentService) {
    this.paymentService = paymentService;
  }

  /**
   * Escucha eventos de asientos reservados exitosamente
   * (desde seat-inventory-service)
   */
  @KafkaListener(
      topics = "${kafka.topics.seat-reserved:seat.reserved}",
      groupId = "${kafka.group-id:payment-service-group}"
  )
  public void onSeatReserved(SeatReservedEvent event) {
    log.info("[PaymentListener] Received SeatReservedEvent | BookingCode: {} | Amount: {}",
        event.getKey(), event.getAmount());

    try {
      // Crear request de pago desde el evento
      PaymentRequestDTO paymentRequest = createPaymentRequestFromEvent(event);

      // Procesar pago
      paymentService.processPayment(paymentRequest);

    } catch (Exception ex) {
      log.error("[PaymentListener] Error processing payment for booking: {}",
          event.getKey(), ex);
    }
  }

  /**
   * Crea un DTO de pago desde el evento de asientos reservados
   */
  private PaymentRequestDTO createPaymentRequestFromEvent(SeatReservedEvent event) {
    return PaymentRequestDTO.builder()
        .bookingCode(event.getKey())
        .userId(event.getUserId())
        .amount(event.getAmount())
        .build();
  }
}
