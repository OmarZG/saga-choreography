package org.zgo.application.dto.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.zgo.common.dto.SeatReservationRequestDTO;
import org.zgo.common.events.BookingCreatedEvent;
import org.zgo.domain.entity.SeatInventory;

import java.util.List;

/**
 * MapStruct mapper for SeatInventory domain
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SeatInventoryMapper {

  /**
   * Convert BookingCreatedEvent to SeatReservationRequestDTO
   */
  @Mapping(source = "key", target = "bookingCode")
  SeatReservationRequestDTO eventToRequestDTO(BookingCreatedEvent event);

  /**
   * Convert list of SeatInventory entities to simple DTO (if needed)
   */
  default List<String> mapSeatIds(List<SeatInventory> seats) {
    if (seats == null) {
      return null;
    }
    return seats.stream()
        .map(SeatInventory::getSeatId)
        .toList();
  }
}
