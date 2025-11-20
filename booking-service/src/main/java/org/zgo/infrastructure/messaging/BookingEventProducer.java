package org.zgo.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.zgo.common.config.KafkaConfigProperties;
import org.zgo.common.events.BookingCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Productor de eventos de Booking
 * Clean Architecture: Infrastructure Layer
 */
@Component
@Slf4j
public class BookingEventProducer {

    private final KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate;
    private final KafkaConfigProperties kafkaConfigProperties;

    public BookingEventProducer(KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate,
                                KafkaConfigProperties kafkaConfigProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaConfigProperties = kafkaConfigProperties;
    }

    /**
     * Publica un evento de reserva creada
     */
    public void publishBookingCreated(BookingCreatedEvent event) {
        String topic = kafkaConfigProperties.getTopics().getBookingCreated();
        log.info("Publishing BookingCreatedEvent to topic: {} - BookingCode: {}", topic, event.getBookingCode());

        kafkaTemplate.send(topic, event.getBookingCode(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("BookingCreatedEvent published successfully: {}", event.getBookingCode());
                    } else {
                        log.error("Error publishing BookingCreatedEvent: {}", event.getBookingCode(), ex);
                    }
                });
    }
}
