package tn.esprit.autoloc.web.controller;

import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.validator.ReservationRequestValidator;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final IReservationService reservationService;
    private final IContratService contratService;
    private final ReservationRequestValidator reservationRequestValidator;

    @GetMapping
    public List<ReservationResponseDTO> findAll() {
        return reservationService.findAll();
    }
    @GetMapping("/chiffre-affaires-agences")
    public List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence() {
        return contratService.chiffreAffaireParAgence();
    }

    @GetMapping("/{id}")
    public ReservationResponseDTO findById(@PathVariable Long id) {
        return reservationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(@Valid @RequestBody ReservationRequestDTO dto,
                                         BindingResult bindingResult) {
        validateRequest(dto, bindingResult);
        return reservationService.create(dto);
    }

    @PutMapping("/{id}")
    public ReservationResponseDTO update(@PathVariable Long id,
                                         @Valid @RequestBody ReservationRequestDTO dto,
                                         BindingResult bindingResult) {
        validateRequest(dto, bindingResult);
        return reservationService.update(id, dto);
    }

    @GetMapping("/recherche")
    public List<ReservationResponseDTO> rechercherParStatut(
            @RequestParam StatutReservation statut) {
        return reservationService.rechercherParStatut(statut);
    }
    @GetMapping("/top-clients")
    public List<TopClientDTO> topClients(
            @RequestParam(defaultValue = "5") int limit) {
        return reservationService.topClients(PageRequest.of(0, limit));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
    }

    private void validateRequest(ReservationRequestDTO dto, BindingResult bindingResult) {
        reservationRequestValidator.validate(dto, bindingResult);
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException(message);
        }
    }
}