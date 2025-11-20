package org.zgo.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción específica para operaciones de pago
 */
public class PaymentException extends ApplicationException {

    public PaymentException(String message) {
        super("PAYMENT_ERROR", message, HttpStatus.PAYMENT_REQUIRED.value());
    }

    public PaymentException(String message, Throwable cause) {
        super("PAYMENT_ERROR", message, HttpStatus.PAYMENT_REQUIRED.value(), cause);
    }

    public static PaymentException paymentFailed(String reason) {
        return new PaymentException("Payment failed: " + reason);
    }

    public static PaymentException invalidAmount(long amount) {
        return new PaymentException("Invalid payment amount: " + amount);
    }

    public static PaymentException bookingNotFound(String bookingId) {
        return new PaymentException("Booking not found for payment processing: " + bookingId);
    }
}
