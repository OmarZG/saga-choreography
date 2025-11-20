package org.zgo.application.port;

import org.zgo.common.dto.SeatReservationRequestDTO;

/**
 * Puerto/Use Case para operaciones de reserva de asientos
 * Clean Architecture: Application Layer
 */
public interface SeatReservationUseCase {

    /**
     * Reserve seats for a booking (used by event listener with amount from event)
     *
     * @param requestDTO Request with booking details
     * @param amount Total amount for the booking (from event)
     * @return true if seats were reserved, false otherwise
     */
    boolean reserveSeats(SeatReservationRequestDTO requestDTO, long amount);

    /**
     * Reserve seats for a booking (used by controller without amount)
     *
     * @param requestDTO Request with booking details
     * @return true if seats were reserved, false otherwise
     */
    default boolean reserveSeats(SeatReservationRequestDTO requestDTO) {
        // When called from controller, use 0 as placeholder amount
        // The actual amount will come from BookingCreatedEvent in production flow
        return reserveSeats(requestDTO, 0L);
    }

    /**
     * Libera asientos reservados
     *
     * @param bookingCode Código de la reserva a liberar
     */
    void releaseSeats(String bookingCode);

    /**
     * Obtiene el número de asientos disponibles para una presentación
     *
     * @param showId ID de la presentación
     * @return Número de asientos disponibles
     */
    long getAvailableSeatsCount(String showId);
}
