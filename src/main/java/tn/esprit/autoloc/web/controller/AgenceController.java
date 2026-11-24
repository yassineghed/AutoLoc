
package tn.esprit.autoloc.web.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;

    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceService.findAll();
    }


    @GetMapping("/{id}")
    public AgenceDTO findById(@PathVariable Long id) {
        return agenceService.findById(id);
    }

    @GetMapping("/recherche")
    public List<AgenceDTO> rechercherParNom(@RequestParam String nom) {
        return agenceService.rechercherParNom(nom);
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO create(@Valid @RequestBody AgenceDTO dto) {
        return agenceService.create(dto);
    }

    @PutMapping("/{id}")
    public AgenceDTO update(
            @PathVariable Long id,
            @Valid @RequestBody AgenceDTO dto) {

        return agenceService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }
}
