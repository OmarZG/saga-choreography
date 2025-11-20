package org.zgo.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.zgo.domain.entity.SeatInventory;

import java.util.List;
import java.util.Optional;

/**
 * Repository para SeatInventory
 * Clean Architecture: Infrastructure Layer
 */
@Repository
public interface SeatInventoryRepository extends JpaRepository<SeatInventory, Long> {

    Optional<SeatInventory> findByShowIdAndSeatIdAndStatus(String showId, String seatId, String status);

    List<SeatInventory> findByShowIdAndStatusIn(String showId, List<String> statuses);

    @Query("SELECT s FROM SeatInventory s WHERE s.showId = :showId AND s.seatId IN :seatIds")
    List<SeatInventory> findByShowIdAndSeatIds(
            @Param("showId") String showId,
            @Param("seatIds") List<String> seatIds
    );

    @Query("SELECT COUNT(s) FROM SeatInventory s WHERE s.showId = :showId AND s.status = 'AVAILABLE'")
    long countAvailableSeats(@Param("showId") String showId);

    List<SeatInventory> findByBookingCode(String bookingCode);
}
