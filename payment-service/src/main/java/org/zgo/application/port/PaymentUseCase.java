package org.zgo.application.port;

import org.zgo.common.dto.PaymentRequestDTO;

/**
 * Puerto/Use Case para operaciones de pago
 * Clean Architecture: Application Layer
 */
public interface PaymentUseCase {

    /**
     * Procesa un pago
     *
     * @param requestDTO Datos de la solicitud de pago
     * @return true si el pago fue exitoso, false si falló
     */
    boolean processPayment(PaymentRequestDTO requestDTO);

    /**
     * Reembolsa un pago
     *
     * @param bookingCode Código de la reserva asociada
     * @return true si el reembolso fue exitoso
     */
    boolean refundPayment(String bookingCode);

    /**
     * Obtiene el estado de un pago
     *
     * @param bookingCode Código de la reserva
     * @return Estado del pago
     */
    String getPaymentStatus(String bookingCode);
}
