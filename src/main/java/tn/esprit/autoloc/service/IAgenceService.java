
package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.AgenceDTO;

public interface IAgenceService {

    AgenceDTO create(AgenceDTO dto);

    AgenceDTO findById(Long id);

    List<AgenceDTO> findAll();

    List<AgenceDTO> rechercherParNom(String nom);
    
    AgenceDTO update(Long id, AgenceDTO dto);

    void deleteById(Long id);

    long count();

    boolean existsById(Long id);
}
