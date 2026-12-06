package com.project.evcharging.energy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/energy")
public class EnergyController {

    private final EnergyService energyService;

    public EnergyController(EnergyService energyService) {
        this.energyService = energyService;
    }

    @GetMapping("/mix")
    public List<DailyEnergyMixResponse> getThreeDayEnergyMix() {
        return energyService.getThreeDayEnergyMix();
    }

    @GetMapping("/optimal-window")
    public OptimalWindowResponse getOptimalChargingWindow(@RequestParam(defaultValue = "2") int hours) {
        return energyService.findOptimalChargingWindow(hours);
    }
}
