package com.project.evcharging.reservation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record CreateReservationRequest(
        @NotNull(message = "You have to choose charger")
        Long chargerId,

        @NotNull(message = "Data and hour is obligatory to choose charger")
        Instant startTime,

        @NotNull(message = "Duration time is needed")
        @Min(value = 1, message = "Minimal usage of charger is 1 hour")
        @Max(value = 6, message = "Maximum usage of charger is 6 hours")
        Integer durationHours
) {
}
