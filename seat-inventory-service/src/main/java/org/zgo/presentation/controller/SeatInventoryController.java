package org.zgo.presentation.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zgo.application.port.SeatReservationUseCase;
import org.zgo.common.response.ApiResponse;
import org.zgo.common.dto.SeatReservationRequestDTO;

/**
 * Controlador para operaciones de Seat Inventory
 * Clean Architecture: Presentation Layer
 */
@RestController
@RequestMapping("/api/v1/seats")
@Slf4j
public class SeatInventoryController {

    private final SeatReservationUseCase seatReservationUseCase;

    public SeatInventoryController(SeatReservationUseCase seatReservationUseCase) {
        this.seatReservationUseCase = seatReservationUseCase;
    }

    /**
     * Reserva múltiples asientos
     * @param requestDTO Datos de la solicitud validados
     * @return Respuesta con resultado de la reserva
     */
    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<Boolean>> reserveSeats(
            @Valid @RequestBody SeatReservationRequestDTO requestDTO) {
        log.info("POST /api/v1/seats/reserve - Reserving seats for booking: {}", 
                requestDTO.getBookingCode());

        boolean reserved = seatReservationUseCase.reserveSeats(requestDTO);

        if (reserved) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(true, "Seats reserved successfully"));
        } else {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("SEAT_RESERVATION_FAILED", "Failed to reserve seats"));
        }
    }

    /**
     * Libera asientos reservados
     * @param requestDTO Datos con bookingCode de los asientos a liberar
     * @return Respuesta de confirmación
     */
    @PostMapping("/release")
    public ResponseEntity<ApiResponse<Void>> releaseSeats(
            @Valid @RequestBody SeatReservationRequestDTO requestDTO) {
        log.info("POST /api/v1/seats/release - Releasing seats for booking: {}", 
                requestDTO.getBookingCode());

        seatReservationUseCase.releaseSeats(requestDTO.getBookingCode());

        return ResponseEntity.ok(ApiResponse.success(null, "Seats released successfully"));
    }

    /**
     * Obtiene el número de asientos disponibles
     * @param showId ID de la presentación
     * @return Respuesta con el conteo de asientos disponibles
     */
    @GetMapping("/available/{showId}")
    public ResponseEntity<ApiResponse<Long>> getAvailableSeats(
            @PathVariable String showId) {
        log.info("GET /api/v1/seats/available/{} - Getting available seats count", showId);

        long availableCount = seatReservationUseCase.getAvailableSeatsCount(showId);

        return ResponseEntity.ok(ApiResponse.success(availableCount, 
                "Available seats count retrieved successfully"));
    }
}
