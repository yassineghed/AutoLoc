package tn.esprit.autoloc.service.impl;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDTO create(VehiculeDTO dto) {
        if (dto.getId() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau véhicule ne doit pas avoir d'identifiant");
        }

        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        verifierVehicule(vehicule);

        if (dto.getAgenceId() == null) {
            throw new IllegalArgumentException("L'identifiant de l'agence est obligatoire");
        }

        vehicule.setAgence(trouverAgence(dto.getAgenceId()));
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toDto(trouverVehicule(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    public VehiculeDTO update(Long id, VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        verifierVehicule(vehicule);

        Vehicule existant = trouverVehicule(id);
        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setCategorie(vehicule.getCategorie());
        existant.setStatut(vehicule.getStatut());

        return vehiculeMapper.toDto(vehiculeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }

        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return vehiculeRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return vehiculeRepository.existsById(id);
    }

    @Override
    public void affecterVehiculeAAgence(Long vehiculeId, Long agenceId) {
        Vehicule vehicule = trouverVehicule(vehiculeId);
        vehicule.setAgence(trouverAgence(agenceId));
        vehiculeRepository.save(vehicule);
    }

    @Override
    public void desaffecterVehiculeDeAgence(Long vehiculeId) {
        Vehicule vehicule = trouverVehicule(vehiculeId);

        if (vehicule.getAgence() == null) {
            throw new IllegalArgumentException("Ce véhicule n'est affecté à aucune agence");
        }

        vehicule.setAgence(null);
        vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByAgenceVille(String ville) {
        return vehiculeRepository.findByAgenceVille(ville).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findByAgenceVilleAndCategorie(
            String ville, CategorieVehicule categorie) {
        return vehiculeRepository.findByAgence_VilleAndCategorie(ville, categorie).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeDTO> findByStatut(StatutVehicule statut, Pageable pageable) {
        return vehiculeRepository.findByStatut(statut, pageable)
                .map(vehiculeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> rechercherVehiculesDisponibles(
            String ville, CategorieVehicule categorie,
            LocalDate dateDebut, LocalDate dateFin) {
        if (!dateDebut.isBefore(dateFin)) {
            throw new IllegalArgumentException(
                    "La date de fin doit être après la date de début");
        }

        return vehiculeRepository
                .rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin)
                .stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> trouverVehiculesAReleaser(LocalDate aujourdhui) {
        return vehiculeRepository.trouverVehiculesAReleaser(aujourdhui).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAllByOrderByTarifJournalierAsc() {
        return vehiculeRepository.findAllByOrderByTarifJournalierAsc().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByIdVehiculeAndStatut(Long vehiculeId, StatutVehicule statut) {
        return vehiculeRepository.existsByIdVehiculeAndStatut(vehiculeId, statut);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    public long testerPerformanceAOP() {
        long debut = System.nanoTime();
        long compteur = 0;
// Boucle temporaire : charge CPU pendant environ 1,5 seconde
        while (System.nanoTime() - debut < 1_500_000_000L) {
            compteur++;
        }
        return compteur;
    }

    private Vehicule trouverVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Agence trouverAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private void verifierVehicule(Vehicule vehicule) {
        if (vehicule.getTarifJournalier() != null
                && vehicule.getTarifJournalier().signum() < 0) {
            throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
        }
    }
}