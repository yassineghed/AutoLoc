
package tn.esprit.autoloc.web.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.service.IContratService;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    // GET /contrats
    @GetMapping
    public List<ContratDTO> findAll() {
        return contratService.findAll();
    }

    // "GET /contrats/{id}"
    @GetMapping("/{id}")
    public ContratDTO findById(@PathVariable Long id) {
        return contratService.findById(id);
    }

    @GetMapping("/echeance-proche")
    public List<Contrat> trouverContratsAEcheanceProche(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate aujourdhui,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateLimite) {
        return contratService.trouverContratsAEcheanceProche(aujourdhui, dateLimite);
    }

    // POST /contrats
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO create(
            @Valid @RequestBody ContratDTO dto) {

        return contratService.create(dto);
    }

    // "PUT /contrats/{id}"
    @PutMapping("/{id}")
    public ContratDTO update(
            @PathVariable Long id,
            @Valid @RequestBody ContratDTO dto) {

        return contratService.update(id, dto);
    }

    // "DELETE /contrats/{id}"
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }
}
