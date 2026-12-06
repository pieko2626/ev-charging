package com.project.evcharging.energy;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

public record CarbonApiResponse(List<GenerationInterval> data) {

    public record GenerationInterval(
            String from,
            String to,
            List<FuelMix> generationmix
    ) {
        public Instant fromInstant() {
            return OffsetDateTime.parse(from).toInstant();
        }

        public Instant toInstant() {
            return OffsetDateTime.parse(to).toInstant();
        }
    }

    public record FuelMix(
            String fuel,
            double perc
    ) {
    }
}