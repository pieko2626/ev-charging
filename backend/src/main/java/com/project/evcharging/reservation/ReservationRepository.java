package com.project.evcharging.reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findAllByOrderByStartTimeAsc();

    @Query("""
           SELECT COUNT(r) > 0 FROM Reservation r
           WHERE r.charger.id = :chargerId
             AND r.startTime < :endTime
             AND r.endTime > :startTime
           """)
    boolean existsOverlappingReservation(
            @Param("chargerId") Long chargerId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );
}
