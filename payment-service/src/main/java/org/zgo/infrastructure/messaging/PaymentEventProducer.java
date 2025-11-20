package org.zgo.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.zgo.common.config.KafkaConfigProperties;
import org.zgo.common.events.PaymentApprovedEvent;
import org.zgo.common.events.PaymentFailedEvent;

/**
 * Productor de eventos de Payment
 * Clean Architecture: Infrastructure Layer
 */
@Component
@Slf4j
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaConfigProperties kafkaConfigProperties;

    public PaymentEventProducer(KafkaTemplate<String, Object> kafkaTemplate,
                                KafkaConfigProperties kafkaConfigProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaConfigProperties = kafkaConfigProperties;
    }

    /**
     * Publica evento de pago aprobado
     */
    public void publishPaymentApproved(String bookingCode, String userId, Long amount, String transactionId) {
        PaymentApprovedEvent event = PaymentApprovedEvent.builder()
                .bookingCode(bookingCode)
                .userId(userId)
                .amount(amount)
                .transactionId(transactionId)
                .build();
        String topic = kafkaConfigProperties.getTopics().getPaymentApproved();

        log.info("Publishing PaymentApprovedEvent to topic: {} - BookingCode: {}", topic, bookingCode);

        kafkaTemplate.send(topic, bookingCode, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("PaymentApprovedEvent published successfully: {}", bookingCode);
                    } else {
                        log.error("Error publishing PaymentApprovedEvent: {}", bookingCode, ex);
                    }
                });
    }

    /**
     * Publica evento de pago fallido
     */
    public void publishPaymentFailed(String bookingCode, String userId, Long amount, String reason) {
        PaymentFailedEvent event = new PaymentFailedEvent(bookingCode, userId, amount, reason);
        String topic = kafkaConfigProperties.getTopics().getPaymentFailed();

        log.warn("Publishing PaymentFailedEvent to topic: {} - BookingCode: {} - Reason: {}", 
                topic, bookingCode, reason);

        kafkaTemplate.send(topic, bookingCode, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("PaymentFailedEvent published successfully: {}", bookingCode);
                    } else {
                        log.error("Error publishing PaymentFailedEvent: {}", bookingCode, ex);
                    }
                });
    }
}
