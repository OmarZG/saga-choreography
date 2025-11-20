package org.zgo.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción específica para operaciones de asientos
 */
public class SeatException extends ApplicationException {

    public SeatException(String message) {
        super("SEAT_ERROR", message, HttpStatus.BAD_REQUEST.value());
    }

    public SeatException(String message, Throwable cause) {
        super("SEAT_ERROR", message, HttpStatus.BAD_REQUEST.value(), cause);
    }

    public static SeatException seatNotAvailable(String seatId) {
        return new SeatException("Seat not available: " + seatId);
    }

    public static SeatException seatsNotFound(String showId) {
        return new SeatException("No seats found for show: " + showId);
    }

    public static SeatException insufficientSeats(String showId, int requested) {
        return new SeatException("Insufficient seats available. Requested: " + requested + " for show: " + showId);
    }
}
