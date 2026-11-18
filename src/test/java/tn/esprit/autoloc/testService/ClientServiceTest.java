
package tn.esprit.autoloc.testService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.service.IClientService;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ClientServiceTest {

    @Autowired
    private IClientService clientService;

    @Test
    void testClientService() {

        // 1. Créer deux clients avec DTO
        ClientDTO c1 = new ClientDTO();
        c1.setNom("Ben Ali");
        c1.setPrenom("Ahmed");
        c1.setEmail("ahmed.test@example.com");
        c1.setDateInscription(LocalDate.now());

        ClientDTO c2 = new ClientDTO();
        c2.setNom("Trabelsi");
        c2.setPrenom("Sami");
        c2.setEmail("sami.test@example.com");
        c2.setDateInscription(LocalDate.now());

        // 2. Enregistrer les clients
        ClientDTO saved1 = clientService.create(c1);
        ClientDTO saved2 = clientService.create(c2);

        assertNotNull(saved1.getId());
        assertNotNull(saved2.getId());

        // 3. Afficher tous les clients
        clientService.findAll().forEach(
                c -> System.out.println(c.getNom())
        );

        // 4. Rechercher un client par son ID
        ClientDTO found = clientService.findById(saved1.getId());

        assertEquals("Ben Ali", found.getNom());

        // 5. Compter les clients
        assertTrue(clientService.count() >= 2);

        // 6. Vérifier l'existence
        assertTrue(clientService.existsById(saved1.getId()));

        // 7. Modifier un client
        saved1.setTelephone("22123456");

        ClientDTO updated = clientService.update(
                saved1.getId(), saved1
        );

        assertEquals("22123456", updated.getTelephone());

        // 8. Supprimer les clients créés
        clientService.deleteById(saved1.getId());
        clientService.deleteById(saved2.getId());

        assertFalse(clientService.existsById(saved1.getId()));
        assertFalse(clientService.existsById(saved2.getId()));

        System.out.println("Test ClientService réussi !");
    }
}
