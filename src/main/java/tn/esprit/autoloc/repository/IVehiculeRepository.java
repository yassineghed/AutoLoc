package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByAgenceVille(String ville);
    Page<Vehicule> findByStatut(StatutVehicule statut, Pageable pageable);
    List<Vehicule> findByStatutAndAgence_IdAgence(
            StatutVehicule statut, Long agenceId);

    List<Vehicule> findByAgence_VilleAndCategorie(
            String ville, CategorieVehicule categorie);

    boolean existsByIdVehiculeAndStatut(
            Long vehiculeId, StatutVehicule statut);

    long countByStatut(StatutVehicule statut);

    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    List<Vehicule> findAllByOrderByTarifJournalierAsc();

    @Query("""
    select distinct v from Vehicule v join v.reservations r
    where v.statut = tn.esprit.autoloc.domain.enums.StatutVehicule.LOUE
      and r.statut = tn.esprit.autoloc.domain.enums.StatutReservation.CONFIRMEE
      and r.dateFin <= :aujourdhui
      and not exists (
          select active.idReservation from Reservation active
          where active.vehicule = v
            and active.statut = tn.esprit.autoloc.domain.enums.StatutReservation.CONFIRMEE
            and active.dateDebut <= :aujourdhui
            and active.dateFin > :aujourdhui
      )
    """)
    List<Vehicule> trouverVehiculesAReleaser(
            @Param("aujourdhui") LocalDate aujourdhui);

    @Query("""
    select v from Vehicule v
    where v.agence.ville = :ville
      and v.categorie = :categorie
      and v.statut = tn.esprit.autoloc.domain.enums.StatutVehicule.DISPONIBLE
      and not exists (
          select r.idReservation from Reservation r
          where r.vehicule = v
            and r.statut in (
                tn.esprit.autoloc.domain.enums.StatutReservation.EN_ATTENTE,
                tn.esprit.autoloc.domain.enums.StatutReservation.CONFIRMEE
            )
            and r.dateDebut < :dateFin
            and r.dateFin > :dateDebut
      )
    """)
    List<Vehicule> rechercherVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}