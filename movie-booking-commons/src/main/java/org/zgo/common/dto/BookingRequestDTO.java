package org.zgo.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para request de booking
 * Incluye todas las validaciones necesarias
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingRequestDTO {

  @NotBlank(message = "Show ID is required")
  @Size(min = 3, max = 50, message = "Show ID must be between 3 and 50 characters")
  @JsonProperty("showId")
  private String showId;

  @NotEmpty(message = "At least one seat must be selected")
  @Size(min = 1, max = 10, message = "Maximum 10 seats can be booked at once")
  @JsonProperty("seatIds")
  private List<@NotBlank(message = "Seat ID cannot be blank") String> seatIds;

  @NotBlank(message = "User ID is required")
  @Size(min = 2, max = 50, message = "User ID must be between 2 and 50 characters")
  @JsonProperty("userId")
  private String userId;

  @NotNull(message = "Amount is required")
  @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
  @JsonProperty("amount")
  private Long amount;
}
