package org.zgo.common.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

/**
 * Evento publicado cuando el pago falla
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentFailedEvent implements Event, Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("bookingCode")
  private String bookingCode;

  @JsonProperty("userId")
  private String userId;

  @JsonProperty("amount")
  private Long amount;

  @JsonProperty("reason")
  private String reason;

  @JsonProperty("timestamp")
  @Builder.Default
  private Instant timestamp = Instant.now();

  // Constructor personalizado
  public PaymentFailedEvent(String bookingCode, String userId, Long amount, String reason) {
    this.bookingCode = bookingCode;
    this.userId = userId;
    this.amount = amount;
    this.reason = reason;
    this.timestamp = Instant.now();
  }

  // Implementación de Event.getKey()
  @Override
  public String getKey() {
    return bookingCode;
  }
}