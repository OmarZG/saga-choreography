package org.zgo.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zgo.application.port.SeatReservationUseCase;
import org.zgo.common.constants.seat.SeatStatus;
import org.zgo.common.dto.SeatReservationRequestDTO;
import org.zgo.common.exception.SeatException;
import org.zgo.domain.entity.SeatInventory;
import org.zgo.infrastructure.messaging.SeatInventoryEventProducer;
import org.zgo.infrastructure.repository.SeatInventoryRepository;

import java.util.List;

/**
 * Implementación de SeatReservationUseCase
 * Clean Architecture: Application Layer - Service/Interactor
 */
@Service
@Slf4j
@Transactional
public class SeatReservationService implements SeatReservationUseCase {

    private final SeatInventoryRepository seatInventoryRepository;
    private final SeatInventoryEventProducer seatEventProducer;

    public SeatReservationService(SeatInventoryRepository seatInventoryRepository,
                                  SeatInventoryEventProducer seatEventProducer) {
        this.seatInventoryRepository = seatInventoryRepository;
        this.seatEventProducer = seatEventProducer;
    }

    @Override
    public boolean reserveSeats(SeatReservationRequestDTO requestDTO, long amount) {
        log.info("[SeatReservation] Attempting to reserve {} seats for show {} | BookingCode: {} | Amount: {}",
                requestDTO.getSeatIds().size(), requestDTO.getShowId(), requestDTO.getBookingCode(), amount);

        try {
            // Validar disponibilidad de asientos
            List<SeatInventory> seats = seatInventoryRepository.findByShowIdAndSeatIds(
                    requestDTO.getShowId(),
                    requestDTO.getSeatIds()
            );

            // Verificar que todos los asientos existen
            if (seats.size() != requestDTO.getSeatIds().size()) {
                String reason = String.format("Only %d of %d seats found for show %s",
                        seats.size(), requestDTO.getSeatIds().size(), requestDTO.getShowId());
                log.warn("[SeatReservation] {}", reason);
                publishSeatRejectedEvent(requestDTO, reason);
                return false;
            }

            // Verificar que todos los asientos están disponibles
            List<SeatInventory> unavailableSeats = seats.stream()
                    .filter(seat -> !seat.isAvailable())
                    .toList();

            if (!unavailableSeats.isEmpty()) {
                String unavailableSeatIds = unavailableSeats.stream()
                        .map(SeatInventory::getSeatId)
                        .toList()
                        .toString();
                String reason = String.format("Seats %s are not available (current status: %s)",
                        unavailableSeatIds,
                        unavailableSeats.get(0).getStatus());
                log.warn("[SeatReservation] {}", reason);
                publishSeatRejectedEvent(requestDTO, reason);
                return false;
            }

            // Reservar asientos usando domain method
            for (SeatInventory seat : seats) {
                seat.reserve(requestDTO.getBookingCode(), requestDTO.getUserId());
                seatInventoryRepository.save(seat);
            }

            log.info("[SeatReservation] Successfully reserved {} seats for booking: {}",
                    seats.size(), requestDTO.getBookingCode());

            // Publicar evento de éxito
            publishSeatReservedEvent(requestDTO, amount);
            return true;

        } catch (IllegalStateException ex) {
            log.error("[SeatReservation] Domain validation failed for booking {}: {}",
                    requestDTO.getBookingCode(), ex.getMessage());
            publishSeatRejectedEvent(requestDTO, ex.getMessage());
            return false;

        } catch (Exception ex) {
            log.error("[SeatReservation] Unexpected error during reservation for booking {}: ",
                    requestDTO.getBookingCode(), ex);
            publishSeatRejectedEvent(requestDTO, "System error: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public void releaseSeats(String bookingCode) {
        log.info("[SeatRelease] Releasing seats for booking: {}", bookingCode);

        List<SeatInventory> reservedSeats = seatInventoryRepository.findByBookingCode(bookingCode);

        if (reservedSeats.isEmpty()) {
            log.warn("[SeatRelease] No seats found for booking: {}", bookingCode);
            return;
        }

        for (SeatInventory seat : reservedSeats) {
            seat.release();
            seatInventoryRepository.save(seat);
        }

        log.info("[SeatRelease] Released {} seats for booking: {}",
                reservedSeats.size(), bookingCode);
    }

    @Override
    @Transactional(readOnly = true)
    public long getAvailableSeatsCount(String showId) {
        return seatInventoryRepository.countAvailableSeats(showId);
    }

    private void publishSeatReservedEvent(SeatReservationRequestDTO requestDTO, long amount) {
        seatEventProducer.publishSeatReserved(
                requestDTO.getBookingCode(),
                requestDTO.getShowId(),
                requestDTO.getUserId(),
                amount
        );
        log.debug("[SeatReservation] Published SeatReservedEvent for booking: {}",
                requestDTO.getBookingCode());
    }

    private void publishSeatRejectedEvent(SeatReservationRequestDTO requestDTO, String reason) {
        seatEventProducer.publishSeatRejected(
                requestDTO.getBookingCode(),
                requestDTO.getShowId(),
                requestDTO.getUserId(),
                reason
        );
        log.debug("[SeatReservation] Published SeatRejectedEvent for booking: {} | Reason: {}",
                requestDTO.getBookingCode(), reason);
    }
}
