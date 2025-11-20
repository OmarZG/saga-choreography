package org.zgo.application.dto.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.zgo.common.dto.PaymentRequestDTO;
import org.zgo.common.events.PaymentApprovedEvent;
import org.zgo.common.events.PaymentFailedEvent;
import org.zgo.common.events.SeatReservedEvent;
import org.zgo.domain.entity.Payment;

/**
 * MapStruct mapper for Payment domain
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface PaymentMapper {

  /**
   * Convert SeatReservedEvent to PaymentRequestDTO
   */
  @Mapping(source = "key", target = "bookingCode")
  PaymentRequestDTO eventToRequestDTO(SeatReservedEvent event);

  /**
   * Convert PaymentRequestDTO to Payment entity
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "status", ignore = true)  // Set by domain method
  @Mapping(target = "transactionId", ignore = true)
  @Mapping(target = "failureReason", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  Payment toEntity(PaymentRequestDTO dto);

  /**
   * Convert Payment to PaymentApprovedEvent
   */
  @Mapping(source = "bookingCode", target = "bookingCode")
  @Mapping(source = "userId", target = "userId")
  @Mapping(source = "amount", target = "amount")
  @Mapping(source = "transactionId", target = "transactionId")
  PaymentApprovedEvent toApprovedEvent(Payment payment);

  /**
   * Convert Payment to PaymentFailedEvent
   */
  @Mapping(source = "bookingCode", target = "bookingCode")
  @Mapping(source = "userId", target = "userId")
  @Mapping(source = "amount", target = "amount")
  @Mapping(source = "failureReason", target = "reason")
  PaymentFailedEvent toFailedEvent(Payment payment);
}
