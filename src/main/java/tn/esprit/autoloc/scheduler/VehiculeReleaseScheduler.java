package tn.esprit.autoloc.scheduler;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehiculeReleaseScheduler {

    private final IVehiculeRepository vehiculeRepository;
    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "0 0 1 * * *", zone = "Africa/Tunis")
    @Transactional
    public void libererVehicules() {
        LocalDate aujourdhui = LocalDate.now(ZoneId.of("Africa/Tunis"));
        List<Vehicule> vehicules = vehiculeRepository
                .trouverVehiculesAReleaser(aujourdhui);

        for (Vehicule vehicule : vehicules) {
            List<Reservation> reservations = reservationRepository
                    .findByVehicule_IdVehiculeAndStatutNot(
                            vehicule.getIdVehicule(), StatutReservation.ANNULEE);

            for (Reservation reservation : reservations) {
                if (reservation.getStatut() == StatutReservation.CONFIRMEE
                        && reservation.getDateFin() != null
                        && reservation.getDateFin().isBefore(aujourdhui)) {
                    reservation.setStatut(StatutReservation.TERMINEE);
                    reservationRepository.save(reservation);
                }
            }

            vehicule.setStatut(StatutVehicule.DISPONIBLE);
            vehiculeRepository.save(vehicule);
            log.info("[SCHEDULER] Vehicule {} libere", vehicule.getImmatriculation());
        }

        log.info("[SCHEDULER] {} vehicule(s) libere(s)", vehicules.size());
    }
}