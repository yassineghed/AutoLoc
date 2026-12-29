package tn.esprit.autoloc.service;

import java.util.List;
import java.util.Optional;

import tn.esprit.autoloc.web.dto.AgenceDTO;

public interface IAgenceService {

    AgenceDTO create(AgenceDTO dto);

    AgenceDTO findById(Long id);

    List<AgenceDTO> findAll();

    AgenceDTO update(Long id, AgenceDTO dto);

    void deleteById(Long id);

    long count();

    boolean existsById(Long id);

    Optional<AgenceDTO> findByVille(String ville);

    void testerExceptionAOP();
}