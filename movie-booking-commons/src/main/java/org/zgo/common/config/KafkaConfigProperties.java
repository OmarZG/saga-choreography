package org.zgo.common.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propiedades de configuración de Kafka
 * Parametrizadas desde application.yml
 */
@Component
@ConfigurationProperties(prefix = "kafka")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KafkaConfigProperties {

    private String bootstrapServers;
    private String groupId;
    private Topics topics = new Topics();

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Topics {
        private String bookingCreated = "booking.created";
        private String seatReserved = "seat.reserved";
        private String seatRejected = "seat.rejected";
        private String paymentApproved = "payment.approved";
        private String paymentFailed = "payment.failed";
        private String bookingCompleted = "booking.completed";
        private String bookingCancelled = "booking.cancelled";
    }
}
