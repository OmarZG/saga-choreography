package org.zgo.presentation.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zgo.application.port.BookingUseCase;
import org.zgo.common.response.ApiResponse;
import org.zgo.common.dto.BookingRequestDTO;
import org.zgo.common.dto.BookingResponseDTO;

/**
 * Controlador para operaciones de Booking
 * Clean Architecture: Presentation Layer
 * Incluye validación automática con @Valid
 */
@RestController
@RequestMapping("/api/v1/bookings")
@Slf4j
public class BookingController {

    private final BookingUseCase bookingUseCase;

    public BookingController(BookingUseCase bookingUseCase) {
        this.bookingUseCase = bookingUseCase;
    }

    /**
     * Crea una nueva reserva
     * @param requestDTO Datos de la reserva validados
     * @return Respuesta con datos de la reserva creada
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponseDTO>> createBooking(
            @Valid @RequestBody BookingRequestDTO requestDTO) {
        log.info("POST /api/v1/bookings - Creating booking for user: {}", requestDTO.getUserId());

        BookingResponseDTO response = bookingUseCase.bookSeats(requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Booking created successfully"));
    }

    /**
     * Obtiene detalles de una reserva
     * @param bookingCode Código de la reserva
     * @return Respuesta con detalles de la reserva
     */
    @GetMapping("/{bookingCode}")
    public ResponseEntity<ApiResponse<BookingResponseDTO>> getBooking(
            @PathVariable String bookingCode) {
        log.info("GET /api/v1/bookings/{} - Retrieving booking details", bookingCode);

        BookingResponseDTO response = bookingUseCase.getBookingDetails(bookingCode);

        return ResponseEntity.ok(ApiResponse.success(response, "Booking retrieved successfully"));
    }

    /**
     * Cancela una reserva
     * @param bookingCode Código de la reserva
     * @param reason Razón de la cancelación
     * @return Respuesta de confirmación
     */
    @DeleteMapping("/{bookingCode}")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(
            @PathVariable String bookingCode,
            @RequestParam String reason) {
        log.info("DELETE /api/v1/bookings/{} - Cancelling booking. Reason: {}", bookingCode, reason);

        bookingUseCase.cancelBooking(bookingCode, reason);

        return ResponseEntity.ok(ApiResponse.success(null, "Booking cancelled successfully"));
    }
}
