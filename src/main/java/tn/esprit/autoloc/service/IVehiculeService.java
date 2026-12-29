package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

public interface IVehiculeService {

    VehiculeDTO create(VehiculeDTO dto);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeDTO dto);

    void deleteById(Long id);

    long count();

    boolean existsById(Long id);

    void affecterVehiculeAAgence(Long vehiculeId, Long agenceId);

    void desaffecterVehiculeDeAgence(Long vehiculeId);

    List<VehiculeDTO> findByAgenceVille(String ville);

    List<VehiculeDTO> findByAgenceVilleAndCategorie(
            String ville, CategorieVehicule categorie);

    Page<VehiculeDTO> findByStatut(StatutVehicule statut, Pageable pageable);

    List<VehiculeDTO> rechercherVehiculesDisponibles(
            String ville, CategorieVehicule categorie,
            LocalDate dateDebut, LocalDate dateFin);

    List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui);

    List<VehiculeDTO> findAllByOrderByTarifJournalierAsc();

    boolean existsByIdVehiculeAndStatut(Long vehiculeId, StatutVehicule statut);

    long testerPerformanceAOP();

    long countByStatut(StatutVehicule statut);
}