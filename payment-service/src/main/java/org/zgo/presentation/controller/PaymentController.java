package org.zgo.presentation.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zgo.application.port.PaymentUseCase;
import org.zgo.common.response.ApiResponse;
import org.zgo.common.dto.PaymentRequestDTO;

/**
 * Controlador para operaciones de Payment
 * Clean Architecture: Presentation Layer
 */
@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
public class PaymentController {

    private final PaymentUseCase paymentUseCase;

    public PaymentController(PaymentUseCase paymentUseCase) {
        this.paymentUseCase = paymentUseCase;
    }

    /**
     * Procesa un pago
     * @param requestDTO Datos de la solicitud validados
     * @return Respuesta con resultado del pago
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Boolean>> processPaymentRequest(
            @Valid @RequestBody PaymentRequestDTO requestDTO) {
        log.info("POST /api/v1/payments - Processing payment for booking: {}", 
                requestDTO.getBookingCode());

        boolean success = paymentUseCase.processPayment(requestDTO);

        if (success) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(ApiResponse.success(true, "Payment processed successfully"));
        } else {
            return ResponseEntity
                    .status(HttpStatus.PAYMENT_REQUIRED)
                    .body(ApiResponse.error("PAYMENT_FAILED", "Payment processing failed"));
        }
    }

    /**
     * Reembolsa un pago
     * @param requestDTO Datos con bookingCode y amount del reembolso
     * @return Respuesta de confirmación
     */
    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<Boolean>> refundPayment(
            @Valid @RequestBody PaymentRequestDTO requestDTO) {
        log.info("POST /api/v1/payments/refund - Refunding payment for booking: {}", 
                requestDTO.getBookingCode());

        boolean success = paymentUseCase.refundPayment(requestDTO.getBookingCode());

        if (success) {
            return ResponseEntity.ok(ApiResponse.success(true, "Payment refunded successfully"));
        } else {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("REFUND_FAILED", "Payment refund failed"));
        }
    }

    /**
     * Obtiene el estado de un pago
     * @param bookingCode Código de la reserva
     * @return Respuesta con el estado del pago
     */
    @GetMapping("/{bookingCode}")
    public ResponseEntity<ApiResponse<String>> getPaymentStatus(
            @PathVariable String bookingCode) {
        log.info("GET /api/v1/payments/{} - Getting payment status", bookingCode);

        String status = paymentUseCase.getPaymentStatus(bookingCode);

        return ResponseEntity.ok(ApiResponse.success(status, "Payment status retrieved successfully"));
    }
}
