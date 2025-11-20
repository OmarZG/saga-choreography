package org.zgo.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.zgo.common.config.KafkaConfigProperties;
import org.zgo.common.events.SeatReservedEvent;
import org.zgo.common.events.SeatRejectedEvent;

/**
 * Productor de eventos de Seat Inventory
 * Clean Architecture: Infrastructure Layer
 */
@Component
@Slf4j
public class SeatInventoryEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaConfigProperties kafkaConfigProperties;

    public SeatInventoryEventProducer(KafkaTemplate<String, Object> kafkaTemplate,
                                      KafkaConfigProperties kafkaConfigProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaConfigProperties = kafkaConfigProperties;
    }

    /**
     * Publica evento de asientos reservados exitosamente
     */
    public void publishSeatReserved(String bookingCode, String showId, String userId, long amount) {
        SeatReservedEvent event = SeatReservedEvent.success(bookingCode, showId, userId, amount);
        String topic = kafkaConfigProperties.getTopics().getSeatReserved();

        log.info("Publishing SeatReservedEvent to topic: {} - BookingCode: {} - Amount: {}",
                topic, bookingCode, amount);

        kafkaTemplate.send(topic, bookingCode, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("SeatReservedEvent published successfully: {}", bookingCode);
                    } else {
                        log.error("Error publishing SeatReservedEvent: {}", bookingCode, ex);
                    }
                });
    }

    /**
     * Publica evento de rechazo de asientos
     */
    public void publishSeatRejected(String bookingCode, String showId, String userId, String reason) {
        SeatRejectedEvent event = SeatRejectedEvent.builder()
                .bookingCode(bookingCode)
                .showId(showId)
                .userId(userId)
                .reason(reason)
                .build();
        String topic = kafkaConfigProperties.getTopics().getSeatRejected();

        log.warn("Publishing SeatRejectedEvent to topic: {} - BookingCode: {} - Reason: {}", 
                topic, bookingCode, reason);

        kafkaTemplate.send(topic, bookingCode, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("SeatRejectedEvent published successfully: {}", bookingCode);
                    } else {
                        log.error("Error publishing SeatRejectedEvent: {}", bookingCode, ex);
                    }
                });
    }
}
