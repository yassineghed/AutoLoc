
package tn.esprit.autoloc.testService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.service.IAgenceService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VehiculeServiceTest {

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    private IAgenceService agenceService;

    @Test
    void testVehiculeService() {

        // 1. Créer une agence de test
        AgenceDTO agence = new AgenceDTO();
        agence.setNom("Agence Test");
        agence.setVille("Tunis");
        agence.setAdresse("Centre-ville");
        agence.setTelephone("71234567");

        AgenceDTO savedAgence = agenceService.create(agence);
        Long agenceId = savedAgence.getId();

        assertNotNull(agenceId);

        try {
            // 2. Créer un véhicule
            VehiculeDTO vehicule = new VehiculeDTO();
            vehicule.setImmatriculation("123-TUN-456");
            vehicule.setMarque("Toyota");
            vehicule.setModele("Corolla");
            vehicule.setCategorie(CategorieVehicule.BERLINE);
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
            vehicule.setTarifJournalier(
                    new BigDecimal("120.00")
            );
            vehicule.setAgenceId(agenceId);

            // CREATE
            VehiculeDTO saved = vehiculeService.create(vehicule);
            Long id = saved.getId();

            assertNotNull(id);
            assertTrue(vehiculeService.existsById(id));

            // READ ALL
            vehiculeService.findAll().forEach(
                    v -> System.out.println(v.getMarque())
            );

            assertTrue(vehiculeService.count() >= 1);

            // READ BY ID
            VehiculeDTO found = vehiculeService.findById(id);

            assertEquals("Toyota", found.getMarque());
            assertEquals(agenceId, found.getAgenceId());

            // UPDATE
            saved.setTarifJournalier(
                    new BigDecimal("150.00")
            );

            VehiculeDTO updated = vehiculeService.update(id, saved);

            assertEquals(
                    0,
                    new BigDecimal("150.00").compareTo(
                            updated.getTarifJournalier()
                    )
            );

            // DELETE
            vehiculeService.deleteById(id);

            assertFalse(vehiculeService.existsById(id));

            System.out.println("Test VehiculeService réussi !");

        } finally {
            // Nettoyage de l'agence de test
            agenceService.deleteById(agenceId);
        }
    }
}
