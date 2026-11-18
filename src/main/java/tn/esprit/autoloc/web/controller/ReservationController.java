
package tn.esprit.autoloc.web.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.service.IReservationService;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    // GET /reservations
    @GetMapping
    public List<ReservationResponseDTO> findAll() {
        return reservationService.findAll();
    }

    // "GET /reservations/{id}"
    @GetMapping("/{id}")
    public ReservationResponseDTO findById(
            @PathVariable Long id) {

        return reservationService.findById(id);
    }

    // POST /reservations
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(
            @Valid @RequestBody ReservationRequestDTO dto) {

        return reservationService.create(dto);
    }

    // "PUT /reservations/{id}"
    @PutMapping("/{id}")
    public ReservationResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequestDTO dto) {

        return reservationService.update(id, dto);
    }

    // "DELETE /reservations/{id}"
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {

        reservationService.deleteById(id);
    }
}
