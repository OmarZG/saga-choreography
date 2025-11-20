package org.zgo.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.zgo.domain.entity.Payment;

import java.util.Optional;

/**
 * Repository para Payment
 * Clean Architecture: Infrastructure Layer
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingCode(String bookingCode);

    boolean existsByBookingCode(String bookingCode);

    Optional<Payment> findByTransactionId(String transactionId);
}
