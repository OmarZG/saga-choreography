package org.zgo.common.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zgo.common.constants.payment.PaymentStatus;

import java.io.Serializable;
import java.time.Instant;

/**
 * Evento publicado cuando el pago se aprueba
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentApprovedEvent implements Event, Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("bookingCode")
  private String bookingCode;

  @JsonProperty("userId")
  private String userId;

  @JsonProperty("amount")
  private Long amount;

  @JsonProperty("transactionId")
  private String transactionId;

  @Builder.Default
  @JsonProperty("status")
  private String status = PaymentStatus.APPROVED.getValue();

  @Builder.Default
  @JsonProperty("timestamp")
  private Instant timestamp = Instant.now();

  // Implementación de Event.getKey()
  @Override
  public String getKey() {
    return bookingCode;
  }
}
