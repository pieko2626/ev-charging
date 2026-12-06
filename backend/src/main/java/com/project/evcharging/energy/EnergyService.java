package com.project.evcharging.energy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EnergyService {

    private static final Set<String> CLEAN_FUELS = Set.of(
            "biomass", "nuclear", "hydro", "wind", "solar"
    );

    private final CarbonIntensityClient client;
    private final Clock clock;

    @Autowired
    public EnergyService(CarbonIntensityClient client) {
        this(client, Clock.systemUTC());
    }

    EnergyService(CarbonIntensityClient client, Clock clock) {
        this.client = client;
        this.clock = clock;
    }

    public List<DailyEnergyMixResponse> getThreeDayEnergyMix() {
        LocalDate today = LocalDate.now(clock);
        LocalDate dayAfterTomorrow = today.plusDays(2);

        Instant from = today.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = today.plusDays(3).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<CarbonApiResponse.GenerationInterval> intervals = client.fetchGenerationMix(from, to);

        Map<LocalDate, List<CarbonApiResponse.GenerationInterval>> byDate = intervals.stream()
                .filter(interval -> {
                    LocalDate slotDate = LocalDate.ofInstant(interval.fromInstant(), ZoneOffset.UTC);
                    return !slotDate.isBefore(today) && !slotDate.isAfter(dayAfterTomorrow);
                })
                .collect(Collectors.groupingBy(
                        interval -> LocalDate.ofInstant(interval.fromInstant(), ZoneOffset.UTC),
                        TreeMap::new,
                        Collectors.toList()
                ));

        List<DailyEnergyMixResponse> result = new ArrayList<>();
        for (Map.Entry<LocalDate, List<CarbonApiResponse.GenerationInterval>> entry : byDate.entrySet()) {
            result.add(calculateDailyMix(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    public OptimalWindowResponse findOptimalChargingWindow(int hours) {
        if (hours < 1 || hours > 6) {
            throw new IllegalArgumentException("Czas ładowania musi mieścić się w przedziale od 1 do 6 godzin.");
        }

        Instant now = Instant.now(clock);
        Instant horizonEnd = now.plus(48, ChronoUnit.HOURS);

        List<CarbonApiResponse.GenerationInterval> futureIntervals = client.fetchGenerationMix(now, horizonEnd)
                .stream()
                .filter(interval -> interval.fromInstant().isAfter(now))
                .sorted(Comparator.comparing(CarbonApiResponse.GenerationInterval::fromInstant))
                .toList();

        int windowSize = hours * 2;
        if (futureIntervals.size() < windowSize) {
            throw new IllegalStateException("Brak wystarczającej liczby prognozowanych przedziałów czasowych.");
        }

        double[] slotCleanPercentages = futureIntervals.stream()
                .mapToDouble(this::calculateIntervalCleanEnergy)
                .toArray();

        double currentSum = 0;
        for (int i = 0; i < windowSize; i++) {
            currentSum += slotCleanPercentages[i];
        }

        double maxSum = currentSum;
        int bestStartIndex = 0;

        for (int i = windowSize; i < slotCleanPercentages.length; i++) {
            currentSum += slotCleanPercentages[i] - slotCleanPercentages[i - windowSize];
            if (currentSum > maxSum) {
                maxSum = currentSum;
                bestStartIndex = i - windowSize + 1;
            }
        }

        Instant windowStart = futureIntervals.get(bestStartIndex).fromInstant();
        Instant windowEnd = futureIntervals.get(bestStartIndex + windowSize - 1).toInstant();
        double averageClean = roundTwoDecimals(maxSum / windowSize);

        return new OptimalWindowResponse(windowStart, windowEnd, hours, averageClean);
    }

    private DailyEnergyMixResponse calculateDailyMix(LocalDate date, List<CarbonApiResponse.GenerationInterval> slots) {
        Map<String, Double> fuelTotals = new LinkedHashMap<>();

        for (CarbonApiResponse.GenerationInterval slot : slots) {
            for (CarbonApiResponse.FuelMix mix : slot.generationmix()) {
                fuelTotals.merge(mix.fuel(), mix.perc(), Double::sum);
            }
        }

        int slotCount = slots.size();
        Map<String, Double> averagedMix = new LinkedHashMap<>();
        double cleanEnergySum = 0.0;

        for (Map.Entry<String, Double> entry : fuelTotals.entrySet()) {
            double avg = roundTwoDecimals(entry.getValue() / slotCount);
            averagedMix.put(entry.getKey(), avg);
            if (CLEAN_FUELS.contains(entry.getKey().toLowerCase())) {
                cleanEnergySum += avg;
            }
        }

        return new DailyEnergyMixResponse(date, averagedMix, roundTwoDecimals(cleanEnergySum));
    }

    private double calculateIntervalCleanEnergy(CarbonApiResponse.GenerationInterval interval) {
        return interval.generationmix().stream()
                .filter(mix -> CLEAN_FUELS.contains(mix.fuel().toLowerCase()))
                .mapToDouble(CarbonApiResponse.FuelMix::perc)
                .sum();
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}