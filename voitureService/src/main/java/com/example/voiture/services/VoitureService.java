package com.example.voiture.services;

import com.example.voiture.entities.Client;
import com.example.voiture.entities.Voiture;
import com.example.voiture.repositories.VoitureRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Business layer of SERVICE-VOITURE.
 *
 * <p>The client is resolved by its logical name (service-client) through the
 * Consul registry: no host or port is hardcoded.</p>
 */
@Service
public class VoitureService {

    private static final String CLIENT_SERVICE_URL = "http://service-client/api/client/";

    private final VoitureRepository voitureRepository;
    private final RestTemplate restTemplate;

    public VoitureService(VoitureRepository voitureRepository, RestTemplate restTemplate) {
        this.voitureRepository = voitureRepository;
        this.restTemplate = restTemplate;
    }

    public List<Voiture> findAll() {
        List<Voiture> voitures = voitureRepository.findAll();
        voitures.forEach(this::enrich);
        return voitures;
    }

    public Voiture findById(Long id) throws Exception {
        Voiture voiture = voitureRepository.findById(id)
                .orElseThrow(() -> new Exception("Voiture not found with ID: " + id));
        enrich(voiture);
        return voiture;
    }

    public List<Voiture> findByClientId(Long clientId) {
        List<Voiture> voitures = voitureRepository.findByClientId(clientId);
        voitures.forEach(this::enrich);
        return voitures;
    }

    public Voiture save(Voiture voiture) {
        return voitureRepository.save(voiture);
    }

    /**
     * A failure of SERVICE-CLIENT must not break the listing: the car is
     * returned without its owner.
     */
    private void enrich(Voiture voiture) {
        try {
            Client client = restTemplate.getForObject(
                    CLIENT_SERVICE_URL + voiture.getClientId(), Client.class);
            voiture.setClient(client);
        } catch (Exception e) {
            System.err.println("Could not fetch client " + voiture.getClientId() + ": " + e.getMessage());
        }
    }
}