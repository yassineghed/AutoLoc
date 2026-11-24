package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;

/**
 * Lecture seule : la création, la modification et la suppression d'un paiement
 * passent par le Contrat (cascade).
 */
public interface IPaiementService {

    PaiementDTO findById(Long id);
    List<PaiementDTO> rechercherParContrat(Long contratId);
    List<PaiementDTO> findAll();
}
