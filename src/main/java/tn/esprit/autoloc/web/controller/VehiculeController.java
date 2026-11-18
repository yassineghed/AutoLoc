
package tn.esprit.autoloc.web.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.service.IVehiculeService;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    // GET /vehicules
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeService.findAll();
    }

    // "GET /vehicules/{id}"
    @GetMapping("/{id}")
    public VehiculeDTO findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    // POST /vehicules
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(
            @Valid @RequestBody VehiculeDTO dto) {

        return vehiculeService.create(dto);
    }

    // "PUT /vehicules/{id}"
    @PutMapping("/{id}")
    public VehiculeDTO update(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeDTO dto) {

        return vehiculeService.update(id, dto);
    }

    // "DELETE /vehicules/{id}"
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // 'PUT /vehicules/{vehiculeId}/agences/{agenceId}'
    @PutMapping("/{vehiculeId}/agences/{agenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterVehiculeAAgence(
            @PathVariable Long vehiculeId,
            @PathVariable Long agenceId) {

        vehiculeService.affecterVehiculeAAgence(
                vehiculeId, agenceId);
    }

    // "PUT /vehicules/{vehiculeId}/desaffecter"
    @PutMapping("/{vehiculeId}/desaffecter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterVehiculeDeAgence(
            @PathVariable Long vehiculeId) {

        vehiculeService.desaffecterVehiculeDeAgence(vehiculeId);
    }
}
