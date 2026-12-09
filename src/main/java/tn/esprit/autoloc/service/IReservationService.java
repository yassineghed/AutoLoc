package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IReservationService {

    ReservationResponseDTO create(ReservationRequestDTO dto);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();

    ReservationResponseDTO update(Long id, ReservationRequestDTO dto);

    void deleteById(Long id);

    long count();

    void annulerReservation(Long id);

    List<ReservationResponseDTO> findByStatut(StatutReservation statut);

    List<TopClientDTO> topClients(Pageable pageable);

    List<ReservationResponseDTO> findByDateDebutBetween(
            LocalDate debut, LocalDate fin);
}