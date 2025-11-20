package org.zgo.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * DTO para response de booking
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingResponseDTO {

  @JsonProperty("bookingCode")
  private String bookingCode;

  @JsonProperty("showId")
  private String showId;

  @JsonProperty("userId")
  private String userId;

  @JsonProperty("seatIds")
  private List<String> seatIds;

  @JsonProperty("amount")
  private Long amount;

  @JsonProperty("status")
  private String status;

  @JsonProperty("createdAt")
  private Instant createdAt;
}
