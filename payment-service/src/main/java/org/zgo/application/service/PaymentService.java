package org.zgo.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zgo.application.port.PaymentUseCase;
import org.zgo.common.constants.payment.PaymentStatus;
import org.zgo.common.dto.PaymentRequestDTO;
import org.zgo.common.exception.PaymentException;
import org.zgo.domain.entity.Payment;
import org.zgo.infrastructure.messaging.PaymentEventProducer;
import org.zgo.infrastructure.repository.PaymentRepository;

import java.util.UUID;

/**
 * Implementación de PaymentUseCase
 * Clean Architecture: Application Layer - Service/Interactor
 */
@Service
@Slf4j
@Transactional
public class PaymentService implements PaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    public PaymentService(PaymentRepository paymentRepository,
                          PaymentEventProducer paymentEventProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
    }

    @Override
    public boolean processPayment(PaymentRequestDTO requestDTO) {
        log.info("[PaymentService] Processing payment | BookingCode: {} | Amount: {}",
                requestDTO.getBookingCode(), requestDTO.getAmount());

        try {
            // Validar que no exista un pago previo
            if (paymentRepository.existsByBookingCode(requestDTO.getBookingCode())) {
                log.warn("[PaymentService] Payment already processed | BookingCode: {}",
                        requestDTO.getBookingCode());
                return false;
            }

            // Validar monto
            if (requestDTO.getAmount() <= 0) {
                throw PaymentException.invalidAmount(requestDTO.getAmount());
            }

            // Crear payment usando factory method
            Payment payment = Payment.createPending(
                    requestDTO.getBookingCode(),
                    requestDTO.getUserId(),
                    requestDTO.getAmount()
            );

            // Simular procesamiento de pago
            boolean paymentSucceeded = simulatePaymentProcessing(requestDTO);

            if (paymentSucceeded) {
                // Aprobar pago usando domain method
                String transactionId = generateTransactionId();
                payment.approve(transactionId);

                Payment savedPayment = paymentRepository.save(payment);
                log.info("[PaymentService] Payment approved | BookingCode: {} | TransactionId: {}",
                        requestDTO.getBookingCode(), transactionId);

                // Publicar evento de éxito
                paymentEventProducer.publishPaymentApproved(
                        requestDTO.getBookingCode(),
                        requestDTO.getUserId(),
                        requestDTO.getAmount(),
                        transactionId
                );

                return true;

            } else {
                // Fallar pago usando domain method
                payment.fail("Payment gateway declined");

                paymentRepository.save(payment);
                log.warn("[PaymentService] Payment failed | BookingCode: {}",
                        requestDTO.getBookingCode());

                // Publicar evento de fallo
                paymentEventProducer.publishPaymentFailed(
                        requestDTO.getBookingCode(),
                        requestDTO.getUserId(),
                        requestDTO.getAmount(),
                        "Payment gateway declined"
                );

                return false;
            }

        } catch (PaymentException ex) {
            log.error("[PaymentService] Payment validation error | BookingCode: {}: {}",
                    requestDTO.getBookingCode(), ex.getMessage());

            // Publicar evento de fallo
            paymentEventProducer.publishPaymentFailed(
                    requestDTO.getBookingCode(),
                    requestDTO.getUserId(),
                    requestDTO.getAmount(),
                    ex.getMessage()
            );

            return false;

        } catch (Exception ex) {
            log.error("[PaymentService] Unexpected error processing payment | BookingCode: {}",
                    requestDTO.getBookingCode(), ex);

            // Crear payment fallido usando factory method y domain method
            Payment payment = Payment.createPending(
                    requestDTO.getBookingCode(),
                    requestDTO.getUserId(),
                    requestDTO.getAmount()
            );
            payment.fail(ex.getMessage());
            paymentRepository.save(payment);

            // Publicar evento de fallo
            paymentEventProducer.publishPaymentFailed(
                    requestDTO.getBookingCode(),
                    requestDTO.getUserId(),
                    requestDTO.getAmount(),
                    ex.getMessage()
            );

            return false;
        }
    }

    @Override
    public boolean refundPayment(String bookingCode) {
        log.info("[PaymentService] Refunding payment | BookingCode: {}", bookingCode);

        Payment payment = paymentRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> PaymentException.bookingNotFound(bookingCode));

        if (!payment.isApproved()) {
            log.warn("[PaymentService] Cannot refund non-approved payment | BookingCode: {} | Status: {}",
                    bookingCode, payment.getStatus());
            return false;
        }

        // Usar domain method para refund
        payment.refund();
        paymentRepository.save(payment);

        log.info("[PaymentService] Payment refunded | BookingCode: {}", bookingCode);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public String getPaymentStatus(String bookingCode) {
        log.info("[PaymentService] Fetching payment status | BookingCode: {}", bookingCode);

        return paymentRepository.findByBookingCode(bookingCode)
                .map(payment -> payment.getStatus().name())
                .orElseThrow(() -> PaymentException.bookingNotFound(bookingCode));
    }

    /**
     * Simula el procesamiento de pago
     * En producción, esto llamaría a un gateway de pago real (Stripe, PayPal, etc.)
     */
    private boolean simulatePaymentProcessing(PaymentRequestDTO requestDTO) {
        log.info("[PaymentService] Simulating payment gateway processing | Amount: {}",
                requestDTO.getAmount());

        // Simular tasa de éxito del 90%
        boolean success = Math.random() < 0.9;

        if (success) {
            log.info("[PaymentService] Payment gateway: Transaction approved");
        } else {
            log.warn("[PaymentService] Payment gateway: Transaction declined");
        }

        return success;
    }

    /**
     * Genera un ID de transacción único
     */
    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
