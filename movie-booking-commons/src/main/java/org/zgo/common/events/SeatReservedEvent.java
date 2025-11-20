package org.zgo.common.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zgo.common.constants.seat.SeatStatus;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SeatReservedEvent implements Event, Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("bookingCode")
  private String bookingCode;

  @JsonProperty("showId")
  private String showId;

  @JsonProperty("userId")
  private String userId;

  @JsonProperty("amount")
  private long amount;

  @Builder.Default
  @JsonProperty("status")
  private String status = SeatStatus.RESERVED.getValue();

  @Builder.Default
  @JsonProperty("timestamp")
  private Instant timestamp = Instant.now();

  public static SeatReservedEvent success(String bookingCode, String showId, String userId, long amount) {
    return SeatReservedEvent.builder()
        .bookingCode(bookingCode)
        .showId(showId)
        .userId(userId)
        .amount(amount)
        .status(SeatStatus.RESERVED.getValue())
        .build();
  }

  // Implementación de Event.getKey()
  @Override
  public String getKey() {
    return this.bookingCode;
  }

  public boolean isSuccessful() {
    return SeatStatus.RESERVED.equals(status);
  }

}