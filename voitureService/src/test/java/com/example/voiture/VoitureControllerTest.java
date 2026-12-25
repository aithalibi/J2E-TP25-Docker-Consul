package com.example.voiture;

import com.example.voiture.entities.Voiture;
import com.example.voiture.repositories.VoitureRepository;
import com.example.voiture.services.VoitureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies persistence, endpoints and the degraded mode when SERVICE-CLIENT
 * is unreachable (Consul disabled in tests).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VoitureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VoitureRepository voitureRepository;

    @Autowired
    private VoitureService voitureService;

    @BeforeEach
    void clean() {
        voitureRepository.deleteAll();
    }

    @Test
    void pingShouldAnswer() throws Exception {
        mockMvc.perform(get("/api/voiture/ping")).andExpect(status().isOk());
    }

    @Test
    void carsShouldBeListedWithoutTheClientService() throws Exception {
        voitureRepository.save(new Voiture(null, "Toyota", "Corolla", "A 25 333", 1L, null));

        mockMvc.perform(get("/api/voiture"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].marque").value("Toyota"))
                .andExpect(jsonPath("$[0].client").doesNotExist());
    }

    @Test
    void unknownCarReturns404() throws Exception {
        mockMvc.perform(get("/api/voiture/9999")).andExpect(status().isNotFound());
    }

    @Test
    void clientIsNullWhenTheClientServiceIsDown() throws Exception {
        Voiture saved = voitureRepository.save(new Voiture(null, "Renault", "Megane", "B 6 3456", 77L, null));

        Voiture found = voitureService.findById(saved.getId());

        assertEquals("Renault", found.getMarque());
        assertNull(found.getClient());
    }

    @Test
    void findByClientIdFiltersLocally() {
        voitureRepository.save(new Voiture(null, "Toyota", "Corolla", "A 25 333", 1L, null));
        voitureRepository.save(new Voiture(null, "Peugeot", "301", "A 55 4444", 2L, null));

        assertEquals(1, voitureService.findByClientId(1L).size());
    }
}