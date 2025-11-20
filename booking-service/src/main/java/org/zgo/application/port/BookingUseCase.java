package org.zgo.application.port;

import org.zgo.common.dto.BookingRequestDTO;
import org.zgo.common.dto.BookingResponseDTO;

/**
 * Puerto/Use Case para operaciones de booking
 * Clean Architecture: Application Layer
 */
public interface BookingUseCase {

    /**
     * Crea una nueva reserva de asientos
     *
     * @param requestDTO Datos de la solicitud
     * @return Respuesta con detalles de la reserva
     */
    BookingResponseDTO bookSeats(BookingRequestDTO requestDTO);

    /**
     * Marca una reserva como confirmada
     *
     * @param bookingCode Código único de la reserva
     */
    void confirmBooking(String bookingCode);

    /**
     * Marca una reserva como cancelada
     *
     * @param bookingCode Código único de la reserva
     * @param reason Razón de la cancelación
     */
    void cancelBooking(String bookingCode, String reason);

    /**
     * Obtiene los detalles de una reserva
     *
     * @param bookingCode Código único de la reserva
     * @return Datos de la reserva
     */
    BookingResponseDTO getBookingDetails(String bookingCode);
}
