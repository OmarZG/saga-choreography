package org.zgo.application.dto.mapper;

import org.zgo.domain.entity.Booking;
import org.zgo.common.dto.BookingRequestDTO;
import org.zgo.common.dto.BookingResponseDTO;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

import org.zgo.common.constants.booking.BookingStatus;

/**
 * Mapper para conversiones entre Booking y DTOs
 * Clean Architecture: Application Layer
 */
@Component
public class BookingMapper {

    /**
     * Convierte BookingRequestDTO a Booking entity
     */
    public Booking toDomain(BookingRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }

        return Booking.create(
                generateBookingCode(),
                requestDTO.getShowId(),
                requestDTO.getSeatIds(),
                requestDTO.getUserId(),
                requestDTO.getAmount()
        );
    }

    /**
     * Convierte Booking entity a BookingResponseDTO
     */
    public BookingResponseDTO toResponse(Booking booking) {
        if (booking == null) {
            return null;
        }

        return BookingResponseDTO.builder()
                .bookingCode(booking.getBookingCode())
                .showId(booking.getShowId())
                .userId(booking.getUserId())
                .seatIds(booking.getSeatIds())
                .amount(booking.getAmount())
                .status(booking.getStatus().name())
                .createdAt(booking.getCreatedAt())
                .build();
    }

    /**
     * Genera un código de booking único
     */
    private String generateBookingCode() {
        return "BK-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
