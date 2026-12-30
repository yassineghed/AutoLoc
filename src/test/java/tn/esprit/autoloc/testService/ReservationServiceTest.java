package tn.esprit.autoloc.testService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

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
    void creeUneReservationEnAttenteAvecTarifPuisLAnnule() {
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

        LocalDate debut = LocalDate.now().plusDays(1);
        ReservationRequestDTO demande = new ReservationRequestDTO();
        demande.setClientId(client.getIdClient());
        demande.setVehiculeId(vehicule.getIdVehicule());
        demande.setDateDebut(debut);
        demande.setDateFin(debut.plusDays(4));

        ReservationResponseDTO creee = reservationService.create(demande);

        assertNotNull(creee.getId());
        assertEquals("EN_ATTENTE", creee.getStatut());
        assertNotNull(creee.getTarifEstime());
        assertTrue(creee.getTarifEstime() > 0);

        reservationService.annulerReservation(creee.getId());

        ReservationResponseDTO annulee = reservationService.findById(creee.getId());
        assertEquals("ANNULEE", annulee.getStatut());
    }
    @Test
    void refuseReservationSansDates() {
        ReservationRequestDTO dto = new ReservationRequestDTO();

        assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.create(dto)
        );
    }

    @Test
    void refuseReservationAvecDatePassee() {
        ReservationRequestDTO dto = new ReservationRequestDTO();

        dto.setDateDebut(LocalDate.now().minusDays(2));
        dto.setDateFin(LocalDate.now().plusDays(2));

        assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.create(dto)
        );
    }

    @Test
    void refuseReservationAvecDateFinInvalide() {
        ReservationRequestDTO dto = new ReservationRequestDTO();

        dto.setDateDebut(LocalDate.now().plusDays(5));
        dto.setDateFin(LocalDate.now().plusDays(2));

        assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.create(dto)
        );
    }
}