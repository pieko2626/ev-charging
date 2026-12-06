package com.project.evcharging.charger;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/chargers")
public class ChargerController {

    private final ChargerRepository chargerRepository;

    public ChargerController(ChargerRepository chargerRepository) {
        this.chargerRepository = chargerRepository;
    }

    @GetMapping
    public List<Charger> getAllChargers() {
        return chargerRepository.findAll();
    }
}
