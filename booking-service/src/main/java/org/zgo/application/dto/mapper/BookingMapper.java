package org.zgo.application.dto.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.zgo.common.dto.BookingRequestDTO;
import org.zgo.common.dto.BookingResponseDTO;
import org.zgo.domain.entity.Booking;

import java.util.UUID;

/**
 * Mapper para conversiones entre Booking y DTOs
 * Clean Architecture: Application Layer
 * Migrado a MapStruct para consistencia con otros servicios
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface BookingMapper {

  /**
   * Convierte BookingRequestDTO a Booking entity
   * Nota: Este método no se usa directamente porque Booking usa un factory method
   * (Booking.create) que establece bookingCode y status automáticamente.
   * Se mantiene para referencia.
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "bookingCode", ignore = true)  // Set by factory method
  @Mapping(target = "status", ignore = true)  // Set by factory method
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  Booking toDomain(BookingRequestDTO requestDTO);

  /**
   * Convierte Booking entity a BookingResponseDTO
   */
  @Mapping(source = "bookingCode", target = "bookingCode")
  @Mapping(source = "showId", target = "showId")
  @Mapping(source = "userId", target = "userId")
  @Mapping(source = "seatIds", target = "seatIds")
  @Mapping(source = "amount", target = "amount")
  @Mapping(source = "createdAt", target = "createdAt")
  @Mapping(target = "status", ignore = true)  // Set in afterMapping
  BookingResponseDTO toResponse(Booking booking);

  /**
   * Post-mapping para convertir el enum status a String
   */
  @AfterMapping
  default void mapStatus(@MappingTarget BookingResponseDTO dto, Booking booking) {
    if (booking.getStatus() != null) {
      dto.setStatus(booking.getStatus().name());
    }
  }

  /**
   * Genera un código de booking único
   * Método helper para uso en el servicio si es necesario
   */
  default String generateBookingCode() {
    return "BK-" + System.currentTimeMillis() + "-" + 
           UUID.randomUUID().toString().substring(0, 8).toUpperCase();
  }
}
