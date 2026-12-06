package com.project.evcharging.energy;

import java.time.Instant;

public record OptimalWindowResponse(
        Instant startTime,
        Instant endTime,
        int durationHours,
        double averageCleanEnergyPercentage
) {
}