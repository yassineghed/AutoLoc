
package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;

public interface IContratService {

    ContratDTO create(ContratDTO dto);

    ContratDTO findById(Long id);

    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    List<ContratDTO> findAll();

    ContratDTO update(Long id, ContratDTO dto);

    void deleteById(Long id);

    List<Contrat> trouverContratsAEcheanceProche(
            LocalDate aujourdhui, LocalDate dateLimite);
}
