package org.zgo.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para request de pago
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequestDTO {

  @NotBlank(message = "Booking code is required")
  @JsonProperty("bookingCode")
  private String bookingCode;

  @NotBlank(message = "User ID is required")
  @JsonProperty("userId")
  private String userId;

  @NotNull(message = "Amount is required")
  @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
  @JsonProperty("amount")
  private Long amount;

  @Pattern(regexp = "^[0-9]{4}-[0-9]{4}-[0-9]{4}-[0-9]{4}$", message = "Invalid card number format")
  @JsonProperty("cardNumber")
  private String cardNumber;
}
