package org.zgo.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción específica para operaciones de booking
 */
public class BookingException extends ApplicationException {

    public BookingException(String message) {
        super("BOOKING_ERROR", message, HttpStatus.BAD_REQUEST.value());
    }

    public BookingException(String message, Throwable cause) {
        super("BOOKING_ERROR", message, HttpStatus.BAD_REQUEST.value(), cause);
    }

    public static BookingException invalidRequest(String message) {
        return new BookingException("Invalid booking request: " + message);
    }

    public static BookingException notFound(String bookingId) {
        return new BookingException("Booking not found: " + bookingId);
    }

    public static BookingException duplicateBooking(String bookingId) {
        return new BookingException("Booking already exists: " + bookingId);
    }
}
