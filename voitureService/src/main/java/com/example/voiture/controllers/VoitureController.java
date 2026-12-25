package com.example.voiture.controllers;

import com.example.voiture.entities.Voiture;
import com.example.voiture.services.VoitureService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints of SERVICE-VOITURE under /api/voiture.
 */
@RestController
@RequestMapping("/api/voiture")
public class VoitureController {

    private final VoitureService voitureService;

    public VoitureController(VoitureService voitureService) {
        this.voitureService = voitureService;
    }

    @GetMapping
    public List<Voiture> findAll() {
        return voitureService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Voiture> findById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(voitureService.findById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/client/{clientId}")
    public List<Voiture> findByClient(@PathVariable Long clientId) {
        return voitureService.findByClientId(clientId);
    }

    @PostMapping
    public ResponseEntity<Voiture> save(@RequestBody Voiture voiture) {
        return new ResponseEntity<>(voitureService.save(voiture), HttpStatus.CREATED);
    }

    @GetMapping("/ping")
    public String ping() {
        return "SERVICE-VOITURE is up";
    }
}