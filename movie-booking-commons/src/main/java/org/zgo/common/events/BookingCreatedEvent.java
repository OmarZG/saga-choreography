package org.zgo.common.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingCreatedEvent implements Event, Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("bookingId")
  private String bookingId;

  @JsonProperty("bookingCode")
  private String bookingCode;

  @JsonProperty("userId")
  private String userId;

  @JsonProperty("showId")
  private String showId;

  @JsonProperty("seatIds")
  private List<String> seatIds;

  @JsonProperty("amount")
  private long amount;

  @JsonProperty("timestamp")
  @Builder.Default
  private Instant timestamp = Instant.now();

  // Constructor personalizado (simplificado usando @Builder)
  public BookingCreatedEvent(String bookingId, String userId, String showId, List<String> seatIds, long amount) {
    this.bookingId = bookingId;
    this.bookingCode = bookingId; // Alias para compatibilidad
    this.userId = userId;
    this.showId = showId;
    this.seatIds = seatIds;
    this.amount = amount;
  }

  // Implementación de Event.getKey()
  @Override
  public String getKey() {
    // Devuelve bookingCode si existe, sino bookingId.
    // Garantiza que siempre haya una clave válida.
    return bookingCode != null ? bookingCode : bookingId;
  }
}