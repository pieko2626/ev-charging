package com.project.evcharging.config;

import com.project.evcharging.charger.Charger;
import com.project.evcharging.charger.ChargerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ChargerRepository chargerRepository;

    public DataInitializer(ChargerRepository chargerRepository) {
        this.chargerRepository = chargerRepository;
    }

    @Override
    public void run(String... args) {
        if (chargerRepository.count() == 0) {
            List<Charger> initialChargers = List.of(
                    new Charger("Charger A1 - Fast DC", "Kraków, ul. Zabłocie 43a"),
                    new Charger("Charger B2 - Standard AC", "Kraków, al. Mickiewicza 30"),
                    new Charger("Charger C3 - Ultra Fast", "Kraków, Rynek Główny 1")
            );
            chargerRepository.saveAll(initialChargers);
        }
    }
}