package tn.esprit.autoloc.service.impl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    public EmployeDTO create(EmployeDTO dto) {
        if (dto.getId() != null) {
            throw new IllegalArgumentException(
                    "Un nouvel employé ne doit pas avoir d'identifiant");
        }

        Employe employe = employeMapper.toEntity(dto);
        verifierEmploye(employe);

        if (dto.getAgenceId() != null) {
            employe.setAgence(trouverAgence(dto.getAgenceId()));
        }

        return employeMapper.toDto(employeRepository.save(employe));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeDTO findById(Long id) {
        return employeMapper.toDto(trouverEmploye(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findAll() {
        return employeRepository.findAll().stream()
                .map(employeMapper::toDto)
                .toList();
    }

    @Override
    public EmployeDTO update(Long id, EmployeDTO dto) {
        Employe employe = trouverEmploye(id);
        Employe donnees = employeMapper.toEntity(dto);
        verifierEmploye(donnees);

        employe.setNom(donnees.getNom());
        employe.setPrenom(donnees.getPrenom());
        employe.setRole(donnees.getRole());

        if (dto.getAgenceId() != null) {
            employe.setAgence(trouverAgence(dto.getAgenceId()));
        }

        return employeMapper.toDto(employeRepository.save(employe));
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return employeRepository.count();
    }

    @Override
    public void affecterEmployeAAgence(Long employeId, Long agenceId) {
        Employe employe = trouverEmploye(employeId);
        employe.setAgence(trouverAgence(agenceId));
        employeRepository.save(employe);
    }

    @Override
    public void desaffecterEmployeDeAgence(Long employeId) {
        Employe employe = trouverEmploye(employeId);

        if (employe.getAgence() == null) {
            throw new IllegalArgumentException("Employé déjà sans agence");
        }

        employe.setAgence(null);
        employeRepository.save(employe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findByAgenceNom(String nomAgence) {
        return employeRepository.findByAgenceNom(nomAgence).stream()
                .map(employeMapper::toDto)
                .toList();
    }

    private Employe trouverEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }

    private Agence trouverAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private void verifierEmploye(Employe employe) {
        if (employe.getNom() == null || employe.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }

        if (employe.getPrenom() == null || employe.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }

        if (employe.getRole() == null) {
            throw new IllegalArgumentException("Le rôle est obligatoire");
        }
    }
}