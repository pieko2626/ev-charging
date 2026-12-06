package com.project.evcharging.energy;

import java.time.LocalDate;
import java.util.Map;

public record DailyEnergyMixResponse(
        LocalDate date,
        Map<String, Double> fuelMix,
        double cleanEnergyPercentage
) {
}