package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;

import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratCreationDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;

public interface IContratService {

    ContratDTO create(ContratCreationDTO dto);

    ContratDTO findById(Long id);

    List<ContratDTO> findAll();

    ContratDTO update(Long id, ContratDTO dto);

    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    List<ContratDTO> trouverContratsAEcheanceProche(
            LocalDate aujourdhui, LocalDate dateLimite);

    void deleteById(Long id);

    long count();
}