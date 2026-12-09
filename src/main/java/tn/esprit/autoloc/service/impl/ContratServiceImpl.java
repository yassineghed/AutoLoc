package tn.esprit.autoloc.service.impl;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratCreationDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;
    private final PaiementMapper paiementMapper;

    @Override
    public ContratDTO create(ContratCreationDTO dto) {
        if (dto.getId() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau contrat ne doit pas avoir d'identifiant");
        }

        Contrat contrat = contratMapper.toEntity(dto);
        verifierMontantTotal(contrat);

        if (dto.getPaiements() != null) {
            for (PaiementDTO paiementDto : dto.getPaiements()) {
                ajouterPaiement(contrat, paiementDto);
            }
        }

        if (dto.getReservationId() != null) {
            Reservation reservation = reservationRepository.findById(dto.getReservationId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Reservation", dto.getReservationId()));

            if (reservation.getContrat() != null) {
                throw new IllegalArgumentException(
                        "Cette réservation est déjà liée à un contrat");
            }

            contrat.setReservation(reservation);
            reservation.setContrat(contrat);
        }

        return contratMapper.toDto(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO findById(Long id) {
        return contratMapper.toDto(trouverContrat(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream()
                .map(contratMapper::toDto)
                .toList();
    }

    @Override
    public ContratDTO update(Long id, ContratDTO dto) {
        Contrat existant = trouverContrat(id);
        Contrat donnees = contratMapper.toEntity(dto);
        verifierMontantTotal(donnees);

        existant.setDateSignature(donnees.getDateSignature());
        existant.setMontantTotal(donnees.getMontantTotal());
        existant.setValide(donnees.isValide());

        return contratMapper.toDto(contratRepository.save(existant));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence() {
        return contratRepository.chiffreAffaireParAgence();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> trouverContratsAEcheanceProche(
            LocalDate aujourdhui, LocalDate dateLimite) {
        return contratRepository.trouverContratsAEcheanceProche(aujourdhui, dateLimite)
                .stream()
                .map(contratMapper::toDto)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        Contrat contrat = trouverContrat(id);
        Reservation reservation = contrat.getReservation();

        if (reservation != null) {
            reservation.setContrat(null);
            contrat.setReservation(null);
        }

        contratRepository.delete(contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return contratRepository.count();
    }

    private Contrat trouverContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private void ajouterPaiement(Contrat contrat, PaiementDTO dto) {
        if (dto == null || dto.getId() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau paiement doit être renseigné et sans identifiant");
        }

        Double montant = dto.getMontant();
        if (montant == null || !Double.isFinite(montant) || montant <= 0) {
            throw new IllegalArgumentException("Le montant du paiement doit être positif");
        }

        Paiement paiement = paiementMapper.toEntity(dto);
        paiement.setContrat(contrat);
        contrat.getPaiements().add(paiement);
    }

    private void verifierMontantTotal(Contrat contrat) {
        if (contrat.getMontantTotal() == null || contrat.getMontantTotal().signum() < 0) {
            throw new IllegalArgumentException(
                    "Le montant total est obligatoire et doit être positif ou égal à zéro");
        }
    }
}