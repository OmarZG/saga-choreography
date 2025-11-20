package org.zgo.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para request de reserva de asientos
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SeatReservationRequestDTO {

  @NotBlank(message = "Booking code is required")
  @JsonProperty("bookingCode")
  private String bookingCode;

  @NotBlank(message = "Show ID is required")
  @JsonProperty("showId")
  private String showId;

  @NotEmpty(message = "At least one seat must be selected")
  @Size(min = 1, max = 10, message = "Maximum 10 seats can be reserved")
  @JsonProperty("seatIds")
  private List<@NotBlank(message = "Seat ID cannot be blank") String> seatIds;

  @NotBlank(message = "User ID is required")
  @JsonProperty("userId")
  private String userId;

}
