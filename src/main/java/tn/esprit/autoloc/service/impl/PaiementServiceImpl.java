
package tn.esprit.autoloc.service.impl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.mapper.PaiementMapper;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.service.IPaiementService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public
class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository paiementRepository;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> rechercherParContrat(Long contratId) {
        return paiementRepository.findByContrat_IdContrat(contratId)
                .stream()
                .map(paiementMapper::toDto)
                .toList();
    }
    @Override
    public PaiementDTO findById(Long id) {

        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Paiement", id));

        return paiementMapper.toDto(paiement);
    }

    @Override
    public List<PaiementDTO> findAll() {

        return paiementRepository.findAll()
                .stream()
                .map(paiementMapper::toDto)
                .toList();
    }
}
