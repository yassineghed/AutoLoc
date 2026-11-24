
package tn.esprit.autoloc.service.impl;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.enums.StatutReservation;

import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import tn.esprit.autoloc.exception.ResourceNotFoundException;

import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.observer.ReservationSubject;
import tn.esprit.autoloc.service.factory.TarificationStrategyFactory;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final ReservationSubject reservationSubject;
    private final IReservationRepository reservationRepository;
    private final TarificationStrategyFactory tarificationStrategyFactory;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;


    @Override
    public ReservationResponseDTO create(ReservationRequestDTO dto) {

        verifierReservation(dto);

        if (dto.getClientId() == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire"
            );
        }

        if (dto.getVehiculeId() == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du véhicule est obligatoire"
            );
        }

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client", dto.getClientId()
                        )
                );

        Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicule", dto.getVehiculeId()
                        )
                );

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);

        Reservation saved = reservationRepository.save(reservation);

        ReservationResponseDTO response = reservationMapper.toDto(saved);

        response.setTarifEstime(
                tarificationStrategyFactory
                        .resolve(saved)
                        .calculerTarif(vehicule, saved)
                        .doubleValue()
        );

        reservationSubject.notifierConfirmation(saved);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> topClients(Pageable pageable) {
        return reservationRepository.topClients(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> rechercherParStatut(StatutReservation statut) {
        return reservationRepository.findByStatut(statut)
                .stream()
                .map(reservationMapper::toDto)
                .toList();
    }


    @Override
    public ReservationResponseDTO creerReservation(Client client) {

        Reservation reservation = Reservation.builder()
                .client(client)
                .dateDebut(LocalDate.now())
                .statut(StatutReservation.CONFIRMEE)
                .build();

        // Pattern Observer
        reservationSubject.notifierConfirmation(reservation);

        return reservationMapper.toDto(reservation);
    }

    @Override
    public ReservationResponseDTO annulerReservation(Long reservationId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reservation", reservationId
                        )
                );

        reservation.setStatut(StatutReservation.ANNULEE);

        Reservation saved = reservationRepository.save(reservation);

        // Pattern Observer
        reservationSubject.notifierAnnulation(saved);

        return reservationMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reservation", id)
                );

        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {

        return reservationRepository.findAll()
                .stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @Override
    public ReservationResponseDTO update(
            Long id, ReservationRequestDTO dto) {

        verifierReservation(dto);

        Reservation existante = reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reservation", id)
                );

        existante.setDateDebut(dto.getDateDebut());
        existante.setDateFin(dto.getDateFin());

        // Le statut et les associations sont conservés.
        // Client, vehicule et contrat ne sont pas modifiés ici.

        Reservation saved = reservationRepository.save(existante);

        return reservationMapper.toDto(saved);
    }

    @Override
    public void deleteById(Long id) {

        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }

        reservationRepository.deleteById(id);
    }

    private void verifierReservation(ReservationRequestDTO dto) {

        if (dto.getDateDebut() == null ||
                dto.getDateFin() == null) {
            throw new IllegalArgumentException(
                    "Les dates de réservation sont obligatoires"
            );
        }

        if (dto.getDateDebut().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La date de début ne peut pas être passée"
            );
        }

        if (!dto.getDateFin().isAfter(dto.getDateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure à la date de début"
            );
        }
    }
}
