
package tn.esprit.autoloc.testService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.service.IAgenceService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AgenceServiceTest {

    @Autowired
    private IAgenceService agenceService;

    @Test
    void testAgenceService() {

        // 1. Création
        AgenceDTO agence = new AgenceDTO();
        agence.setNom("Agence Test");
        agence.setVille("Monastir");
        agence.setAdresse("Centre-ville");
        agence.setTelephone("73111222");

        AgenceDTO saved = agenceService.create(agence);
        Long id = saved.getId();

        assertNotNull(id);
        System.out.println("Agence créée : " + id);

        // 2. Liste
        assertTrue(
                agenceService.findAll().stream()
                        .anyMatch(a -> id.equals(a.getId()))
        );

        // 3. Recherche
        AgenceDTO found = agenceService.findById(id);
        assertEquals("Agence Test", found.getNom());

        // 4. Comptage
        assertTrue(agenceService.count() >= 1);

        // 5. Existence
        assertTrue(agenceService.existsById(id));

        // 6. Modification
        saved.setVille("Tunis");

        AgenceDTO updated = agenceService.update(id, saved);
        assertEquals("Tunis", updated.getVille());

        // 7. Suppression
        agenceService.deleteById(id);

        assertFalse(agenceService.existsById(id));

        System.out.println("Test AgenceService réussi !");
    }
}
