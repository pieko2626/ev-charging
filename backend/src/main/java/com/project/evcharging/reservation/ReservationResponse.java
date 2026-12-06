package com.project.evcharging.reservation;

import java.time.Instant;

public record ReservationResponse(
        Long id,
        Long chargerId,
        String chargerName,
        String chargerLocation,
        Instant startTime,
        Instant endTime
) {
    public static ReservationResponse fromEntity(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getCharger().getId(),
                reservation.getCharger().getName(),
                reservation.getCharger().getLocation(),
                reservation.getStartTime(),
                reservation.getEndTime()
        );
    }
}
