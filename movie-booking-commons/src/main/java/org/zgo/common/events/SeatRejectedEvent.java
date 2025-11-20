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
public class SeatRejectedEvent implements Event, Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("bookingCode")
  private String bookingCode;

  @JsonProperty("showId")
  private String showId;

  @JsonProperty("userId")
  private String userId;

  @JsonProperty("reason")
  private String reason;

  @Builder.Default
  @JsonProperty("timestamp")
  private Instant timestamp = Instant.now();

  @JsonProperty("status")
  private String status = SeatStatus.REJECTED.getValue();

  // Implementación de Event.getKey()
  @Override
  public String getKey() {
    return bookingCode;
  }
}
