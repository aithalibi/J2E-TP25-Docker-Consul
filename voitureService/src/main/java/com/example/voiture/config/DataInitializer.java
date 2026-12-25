package com.example.voiture.config;

import com.example.voiture.entities.Voiture;
import com.example.voiture.repositories.VoitureRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Seeds three cars pointing to the client ids 1 and 2.
 */
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seed(VoitureRepository voitureRepository) {
        return args -> {
            if (voitureRepository.count() > 0) {
                return;
            }
            voitureRepository.save(new Voiture(null, "Toyota", "Corolla", "A 25 333", 1L, null));
            voitureRepository.save(new Voiture(null, "Renault", "Megane", "B 6 3456", 1L, null));
            voitureRepository.save(new Voiture(null, "Peugeot", "301", "A 55 4444", 2L, null));
            System.out.println("Seeded " + voitureRepository.count() + " cars.");
        };
    }
}