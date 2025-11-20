package org.zgo.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.zgo.application.service.BookingService;
import org.zgo.common.events.PaymentApprovedEvent;
import org.zgo.common.events.PaymentFailedEvent;
import org.zgo.common.events.SeatRejectedEvent;

/**
 * Consumidor de eventos para Booking Service
 * Clean Architecture: Infrastructure Layer
 */
@Component
@Slf4j
public class BookingEventListener {

    private final BookingService bookingService;

    public BookingEventListener(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * Escucha eventos de asientos reservados exitosamente
     * (desde seat-inventory-service)
     */
    @KafkaListener(
            topics = "${kafka.topics.seat-reserved:seat.reserved}",
            groupId = "${kafka.group-id:booking-service-group}"
    )
    public void onSeatReserved(String message) {
        log.info("BookingListener: Seat reserved event received: {}", message);
        // Implementar lógica si es necesaria
    }

    /**
     * Escucha eventos de rechazo de asientos
     * (desde seat-inventory-service)
     */
    @KafkaListener(
            topics = "${kafka.topics.seat-rejected:seat.rejected}",
            groupId = "${kafka.group-id:booking-service-group}"
    )
    public void onSeatRejected(SeatRejectedEvent event) {
        log.warn("BookingListener: Seat rejected event received - BookingCode: {}, Reason: {}",
                event.getBookingCode(), event.getReason());

        bookingService.markBookingAsFailed(event.getBookingCode(),
                "Seats not available: " + event.getReason());
    }

    /**
     * Escucha eventos de pago aprobado
     * (desde payment-service)
     */
    @KafkaListener(
            topics = "${kafka.topics.payment-approved:payment.approved}",
            groupId = "${kafka.group-id:booking-service-group}"
    )
    public void onPaymentApproved(PaymentApprovedEvent event) {
        log.info("BookingListener: Payment approved - BookingCode: {}", event.getBookingCode());

        bookingService.confirmBooking(event.getBookingCode());
    }

    /**
     * Escucha eventos de pago fallido
     * (desde payment-service)
     */
    @KafkaListener(
            topics = "${kafka.topics.payment-failed:payment.failed}",
            groupId = "${kafka.group-id:booking-service-group}"
    )
    public void onPaymentFailed(PaymentFailedEvent event) {
        log.warn("BookingListener: Payment failed - BookingCode: {}, Reason: {}",
                event.getBookingCode(), event.getReason());

        bookingService.cancelBooking(event.getBookingCode(),
                "Payment failed: " + event.getReason());
    }
}
