
package tn.esprit.autoloc.service.impl;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.IContratService;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public ContratDTO create(ContratDTO dto) {

        if (dto.getId() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau contrat ne doit pas avoir d'identifiant"
            );
        }

        Contrat contrat = contratMapper.toEntity(dto);

        verifierContrat(contrat);

        if (dto.getReservationId() != null) {
            Reservation reservation = reservationRepository
                    .findById(dto.getReservationId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Reservation", dto.getReservationId()
                            )
                    );

            contrat.setReservation(reservation);
        }

        // Conservation de la liaison des paiements en cascade.
        if (contrat.getPaiements() != null) {
            contrat.getPaiements().forEach(
                    paiement -> paiement.setContrat(contrat)
            );
        }

        Contrat saved = contratRepository.save(contrat);

        return contratMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence() {
        return contratRepository.chiffreAffaireParAgence();
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO findById(Long id) {

        Contrat contrat = contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contrat", id)
                );

        return contratMapper.toDto(contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> trouverContratsAEcheanceProche(
            LocalDate aujourdhui, LocalDate dateLimite) {
        return contratRepository.trouverContratsAEcheanceProche(aujourdhui, dateLimite);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {

        return contratRepository.findAll()
                .stream()
                .map(contratMapper::toDto)
                .toList();
    }

    @Override
    public ContratDTO update(Long id, ContratDTO dto) {

        Contrat contrat = contratMapper.toEntity(dto);

        verifierContrat(contrat);

        Contrat existant = contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contrat", id)
                );

        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setDateSignature(contrat.getDateSignature());
        existant.setValide(contrat.isValide());

        // Paiements et réservation existants conservés.

        Contrat saved = contratRepository.save(existant);

        return contratMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {

        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }

        contratRepository.deleteById(id);
    }

    private void verifierContrat(Contrat contrat) {

        if (contrat.getMontantTotal() != null
                && contrat.getMontantTotal().signum() < 0) {

            throw new IllegalArgumentException(
                    "Le montant total ne peut pas être négatif"
            );
        }
    }
}
