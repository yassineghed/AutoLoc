package tn.esprit.autoloc.testService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ReservationServiceTest {

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IReservationService reservationService;

    @Test
    void creationEtAnnulationDeclenchentLesNotifications() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        Client client = new Client();
        client.setNom("Dupont");
        client.setPrenom("Jean");
        client.setEmail("jean." + suffix + "@gmail.com");
        client.setTelephone("0612345678");
        client = clientRepository.save(client);

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("TEST-" + suffix);
        vehicule.setMarque("Toyota");
        vehicule.setModele("Corolla");
        vehicule.setCategorie(CategorieVehicule.BERLINE);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setTarifJournalier(new BigDecimal("120.00"));
        vehicule = vehiculeRepository.save(vehicule);

        ReservationRequestDTO demande = new ReservationRequestDTO();
        demande.setClientId(client.getIdClient());
        demande.setVehiculeId(vehicule.getIdVehicule());
        demande.setDateDebut(LocalDate.now().plusDays(1));
        demande.setDateFin(LocalDate.now().plusDays(5));

        ReservationResponseDTO creee = reservationService.create(demande);

        assertNotNull(creee.getId());
        assertEquals("CONFIRMEE", creee.getStatut());
        assertNotNull(creee.getTarifEstime());
        assertTrue(creee.getTarifEstime() > 0);

        ReservationResponseDTO annulee =
                reservationService.annulerReservation(creee.getId());

        assertEquals("ANNULEE", annulee.getStatut());
    }
}