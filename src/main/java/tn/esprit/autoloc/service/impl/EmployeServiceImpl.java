package tn.esprit.autoloc.service.impl;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.IAgenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.service.IEmployeService;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;

    @Override
    public Employe create(Employe employe) {
        if (employe.getIdEmploye() != null) {
            throw new IllegalArgumentException(
                    "Un nouvel employé ne doit pas avoir d'identifiant"
            );
        }

        // Vérifier le nom et le rôle avant l'enregistrement
        verifierEmploye(employe);

        return employeRepository.save(employe);
    }

    private void verifierEmploye(Employe employe) {

        if (employe.getNom() == null
                || employe.getNom().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de l'employé est obligatoire"
            );
        }

        if (employe.getRole() == null) {
            throw new IllegalArgumentException(
                    "Le rôle de l'employé est obligatoire"
            );
        }
    }

    @Override
    public Employe findById(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employe", id)
                );
    }

    @Override
    public List<Employe> rechercherParNom(String nom) {
        return employeRepository.findByNomContaining(nom);
    }

    @Override
    public List<Employe> findAll() {
        return employeRepository.findAll();
    }

    @Override
    public Employe update(Long id, Employe employe) {

        // Vérifier les données reçues
        verifierEmploye(employe);

        // Rechercher l'employé existant
        Employe existant = findById(id);

        // Modifier les attributs
        existant.setNom(employe.getNom());
        existant.setPrenom(employe.getPrenom());
        existant.setRole(employe.getRole());

        // Ne pas modifier l'agence ici :
        // la gestion des associations est traitée séparément

        return employeRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }

        employeRepository.deleteById(id);
    }


    @Override
    @Transactional
    public void affecterEmployeAAgence(Long employeId, Long agenceId) {
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employe", employeId)
                );

        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Agence", agenceId)
                );

        employe.setAgence(agence);
        employeRepository.save(employe);
    }

    @Override
    @Transactional
    public void desaffecterEmployeDeAgence(Long employeId) {
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employe", employeId)
                );

        if (employe.getAgence() == null) {
            throw new IllegalArgumentException(
                    "Cet employé n'est affecté à aucune agence"
            );
        }

        employe.setAgence(null);
        employeRepository.save(employe);
    }
}
