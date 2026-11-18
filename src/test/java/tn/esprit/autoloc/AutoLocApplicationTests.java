
package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.ModePaiement;
import tn.esprit.autoloc.domain.enums.RoleEmploye;
import tn.esprit.autoloc.domain.enums.StatutVehicule;

import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.IReservationService;

import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AutoLocApplicationTests {

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IEmployeRepository employeRepository;

    @Autowired
    private IMaintenanceRepository maintenanceRepository;

    @Autowired
    private IPaiementRepository paiementRepository;

    @Autowired
    private IReservationService reservationService;

    // ============================================================
    // TEST 1 : AGENCE
    // ============================================================

    @Test
    void testAgenceRepository() {

        long nombreAvant = agenceRepository.count();

        Agence agence = new Agence();
        agence.setNom("Agence Test");
        agence.setVille("Tunis");
        agence.setAdresse("Centre-ville");
        agence.setTelephone("73111222");

        Agence saved = agenceRepository.save(agence);

        assertNotNull(saved.getIdAgence());

        Long id = saved.getIdAgence();

        List<Agence> agences = agenceRepository.findAll();

        assertTrue(
                agences.stream()
                        .anyMatch(a -> id.equals(a.getIdAgence()))
        );

        assertEquals(nombreAvant + 1, agenceRepository.count());

        Agence found = agenceRepository.findById(id)
                .orElseThrow();

        assertEquals("Agence Test", found.getNom());

        assertTrue(agenceRepository.existsById(id));

        agenceRepository.deleteById(id);

        assertFalse(agenceRepository.existsById(id));

        System.out.println("Test Agence réussi !");
    }

    // ============================================================
    // TEST 2 : CLIENT
    // ============================================================

    @Test
    void testClientRepository() {

        long nombreAvant = clientRepository.count();

        String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Client client1 = new Client();
        client1.setNom("Ben Ali");
        client1.setPrenom("Ahmed");
        client1.setEmail("ahmed." + suffix + "@example.com");
        client1.setTelephone("22111222");
        client1.setNumPermis("TN1" + suffix);
        client1.setDateInscription(LocalDate.now());

        Client client2 = new Client();
        client2.setNom("Trabelsi");
        client2.setPrenom("Yassine");
        client2.setEmail("yassine." + suffix + "@example.com");
        client2.setTelephone("22333444");
        client2.setNumPermis("TN2" + suffix);
        client2.setDateInscription(LocalDate.now());

        Client saved1 = clientRepository.save(client1);
        Client saved2 = clientRepository.save(client2);

        assertNotNull(saved1.getIdClient());
        assertNotNull(saved2.getIdClient());

        List<Client> clients = clientRepository.findAll();

        assertTrue(clients.size() >= nombreAvant + 2);

        Client found = clientRepository
                .findById(saved1.getIdClient())
                .orElseThrow();

        assertEquals("Ben Ali", found.getNom());

        assertTrue(
                clientRepository.existsById(saved1.getIdClient())
        );

        assertFalse(clientRepository.existsById(-1L));

        assertEquals(nombreAvant + 2, clientRepository.count());

        System.out.println("Test Client réussi !");
    }

    // ============================================================
    // TEST 3 : VEHICULE
    // ============================================================

    @Test
    void testVehiculeRepository() {

        long nombreAvant = vehiculeRepository.count();

        String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("TUN-" + suffix);
        vehicule.setMarque("Toyota");
        vehicule.setModele("Corolla");
        vehicule.setCategorie(CategorieVehicule.BERLINE);
        vehicule.setTarifJournalier(new BigDecimal("120.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);

        Vehicule saved = vehiculeRepository.save(vehicule);

        Long id = saved.getIdVehicule();

        assertNotNull(id);

        assertTrue(
                vehiculeRepository.findAll()
                        .stream()
                        .anyMatch(v -> id.equals(v.getIdVehicule()))
        );

        assertEquals(
                nombreAvant + 1,
                vehiculeRepository.count()
        );

        saved.setTarifJournalier(new BigDecimal("150.00"));

        vehiculeRepository.save(saved);

        Vehicule found = vehiculeRepository.findById(id)
                .orElseThrow();

        assertEquals(
                0,
                new BigDecimal("150.00")
                        .compareTo(found.getTarifJournalier())
        );

        vehiculeRepository.deleteById(id);

        assertFalse(vehiculeRepository.existsById(id));

        System.out.println("Test Vehicule réussi !");
    }

    // ============================================================
    // TEST 4 : EMPLOYE
    // ============================================================

    @Test
    void testEmployeRepository() {

        Employe employe = new Employe();

        employe.setNom("Ben Ali");
        employe.setPrenom("Sami");
        employe.setRole(RoleEmploye.values()[0]);

        Employe saved = employeRepository.save(employe);

        Long id = saved.getIdEmploye();

        assertNotNull(id);

        assertTrue(
                employeRepository.findAll()
                        .stream()
                        .anyMatch(e -> id.equals(e.getIdEmploye()))
        );

        Employe found = employeRepository.findById(id)
                .orElseThrow();

        assertEquals("Ben Ali", found.getNom());

        assertTrue(employeRepository.existsById(id));

        employeRepository.deleteById(id);

        assertFalse(employeRepository.existsById(id));

        System.out.println("Test Employe réussi !");
    }

    // ============================================================
    // TEST 5 : MAINTENANCE
    // ============================================================

    @Test
    void testMaintenanceRepository() {

        Maintenance maintenance = new Maintenance();

        maintenance.setDateDebut(LocalDate.now());
        maintenance.setDateFin(LocalDate.now().plusDays(2));
        maintenance.setDescription(
                "Révision et contrôle du véhicule"
        );

        Maintenance saved =
                maintenanceRepository.save(maintenance);

        Long id = saved.getIdMaintenance();

        assertNotNull(id);

        assertTrue(
                maintenanceRepository.findAll()
                        .stream()
                        .anyMatch(m -> id.equals(m.getIdMaintenance()))
        );

        Maintenance found = maintenanceRepository.findById(id)
                .orElseThrow();

        assertEquals(
                "Révision et contrôle du véhicule",
                found.getDescription()
        );

        assertTrue(maintenanceRepository.existsById(id));

        maintenanceRepository.deleteById(id);

        assertFalse(maintenanceRepository.existsById(id));

        System.out.println("Test Maintenance réussi !");
    }

    // ============================================================
    // TEST 6 : PAIEMENT
    // ============================================================

    @Test
    void testPaiementRepository() {

        Paiement paiement = new Paiement();

        paiement.setMontant(new BigDecimal("250.00"));
        paiement.setDatePaiement(LocalDate.now());
        paiement.setModePaiement(ModePaiement.CARTE);

        Paiement saved = paiementRepository.save(paiement);

        Long id = saved.getIdPaiement();

        assertNotNull(id);

        assertTrue(
                paiementRepository.findAll()
                        .stream()
                        .anyMatch(p -> id.equals(p.getIdPaiement()))
        );

        Paiement found = paiementRepository.findById(id)
                .orElseThrow();

        assertEquals(
                0,
                new BigDecimal("250.00")
                        .compareTo(found.getMontant())
        );

        assertTrue(paiementRepository.existsById(id));

        paiementRepository.deleteById(id);

        assertFalse(paiementRepository.existsById(id));

        System.out.println("Test Paiement réussi !");
    }

    // ============================================================
    // TEST 7 : RESERVATION + OBSERVER
    // ============================================================

    @Test
    void reservationServiceTest() {

        String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        // 1. Créer un client
        Client client = new Client();
        client.setNom("Dupont");
        client.setPrenom("Jean");
        client.setEmail("jean." + suffix + "@gmail.com");
        client.setTelephone("0612345678");

        Client savedClient = clientRepository.save(client);

        // 2. Tester la notification de confirmation
        ReservationResponseDTO confirmation =
                reservationService.creerReservation(savedClient);

        assertNotNull(confirmation);

        assertEquals(
                "CONFIRMEE",
                String.valueOf(confirmation.getStatut())
        );

        System.out.println(
                "Notification de confirmation déclenchée"
        );

        // 3. Créer un véhicule
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("TEST-" + suffix);
        vehicule.setMarque("Toyota");
        vehicule.setModele("Corolla");
        vehicule.setCategorie(CategorieVehicule.BERLINE);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setTarifJournalier(
                new BigDecimal("120.00")
        );

        Vehicule savedVehicule =
                vehiculeRepository.save(vehicule);

        // 4. Préparer une réservation DTO
        ReservationRequestDTO dto =
                new ReservationRequestDTO();

        dto.setClientId(savedClient.getIdClient());
        dto.setVehiculeId(savedVehicule.getIdVehicule());
        dto.setDateDebut(LocalDate.now().plusDays(1));
        dto.setDateFin(LocalDate.now().plusDays(5));

        // 5. Créer une réservation
        ReservationResponseDTO saved =
                reservationService.create(dto);

        assertNotNull(saved.getId());

        assertEquals(
                "CONFIRMEE",
                String.valueOf(saved.getStatut())
        );

        // 6. Annuler la réservation
        ReservationResponseDTO annulee =
                reservationService.annulerReservation(saved.getId());

        assertEquals(
                "ANNULEE",
                String.valueOf(annulee.getStatut())
        );

        // 7. Vérifier le statut dans le service
        ReservationResponseDTO found =
                reservationService.findById(saved.getId());

        assertEquals(
                "ANNULEE",
                String.valueOf(found.getStatut())
        );

        System.out.println("Test Observer réussi !");
    }
}
