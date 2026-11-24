package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Reservation;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClientIdClient(Long idClient);

    List<Reservation> findByVehicule_IdVehiculeAndStatutNot(
            Long vehiculeId, StatutReservation statut);

    List<Reservation> findByStatut(StatutReservation statut);

    List<Reservation> findByDateDebutBetween(LocalDate debut, LocalDate fin);

    List<Reservation> findByDateFinAfter(LocalDate date);

    List<Reservation> findByStatutAndVehicule_Agence_IdAgence(
            StatutReservation statut, Long agenceId);

    boolean existsByVehicule_IdVehiculeAndStatut(
            Long vehiculeId, StatutReservation statut);

    @Query("""
    select new tn.esprit.autoloc.web.dto.TopClientDTO(
        c.idClient, c.nom, c.prenom, count(r)
    )
    from Reservation r
    join r.client c
    group by c.idClient, c.nom, c.prenom
    order by count(r) desc
    """)
    List<TopClientDTO> topClients(Pageable pageable);
}