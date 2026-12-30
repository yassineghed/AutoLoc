package tn.esprit.autoloc.service.impl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.factory.TarificationStrategyFactory;
import tn.esprit.autoloc.service.observer.ReservationSubject;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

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
        Reservation reservation = new Reservation();
        renseignerReservation(reservation, dto);
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        return convertirEnDto(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {
        return convertirEnDto(trouverReservation(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream()
                .map(this::convertirEnDto)
                .toList();
    }

    @Override
    public ReservationResponseDTO update(Long id, ReservationRequestDTO dto) {
        Reservation reservation = trouverReservation(id);
        renseignerReservation(reservation, dto);

        return convertirEnDto(reservationRepository.save(reservation));
    }

    @Override
    public void deleteById(Long id) {
        reservationRepository.delete(trouverReservation(id));
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return reservationRepository.count();
    }

    @Override
    public void annulerReservation(Long id) {
        Reservation reservation = trouverReservation(id);
        reservation.setStatut(StatutReservation.ANNULEE);

        Reservation sauvegardee = reservationRepository.save(reservation);
        reservationSubject.notifierAnnulation(sauvegardee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByStatut(StatutReservation statut) {
        return reservationRepository.findByStatut(statut).stream()
                .map(this::convertirEnDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> topClients(Pageable pageable) {
        return reservationRepository.topClients(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByDateDebutBetween(
            LocalDate debut, LocalDate fin) {
        return reservationRepository.findByDateDebutBetween(debut, fin).stream()
                .map(this::convertirEnDto)
                .toList();
    }

    private Reservation trouverReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private void renseignerReservation(
            Reservation reservation, ReservationRequestDTO dto) {
        verifierDates(dto);

        if (dto.getClientId() == null || dto.getVehiculeId() == null) {
            throw new IllegalArgumentException(
                    "Les identifiants du client et du véhicule sont obligatoires");
        }

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Client", dto.getClientId()));

        Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vehicule", dto.getVehiculeId()));

        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
    }

    private void verifierDates(ReservationRequestDTO dto) {
        verifierDatesObligatoires(dto);
        verifierDateDebut(dto);
        verifierDateFin(dto);
    }

    private void verifierDatesObligatoires(ReservationRequestDTO dto) {
        if (dto.getDateDebut() == null || dto.getDateFin() == null) {
            throw new IllegalArgumentException(
                    "Les dates sont obligatoires");
        }
    }

    private void verifierDateDebut(ReservationRequestDTO dto) {
        if (dto.getDateDebut().isBefore(
                LocalDate.now(ZoneId.of("Africa/Tunis")))) {

            throw new IllegalArgumentException(
                    "La date de début ne peut pas être passée");
        }
    }

    private void verifierDateFin(ReservationRequestDTO dto) {
        if (!dto.getDateFin().isAfter(dto.getDateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin doit être postérieure à la date de début");
        }
    }

    private ReservationResponseDTO convertirEnDto(Reservation reservation) {
        ReservationResponseDTO dto = reservationMapper.toDto(reservation);
        Vehicule vehicule = reservation.getVehicule();

        if (vehicule != null && vehicule.getTarifJournalier() != null
                && reservation.getDateDebut() != null
                && reservation.getDateFin() != null) {
            dto.setTarifEstime(tarificationStrategyFactory.resolve(reservation)
                    .calculerTarif(vehicule, reservation)
                    .doubleValue());
        }

        return dto;
    }
}