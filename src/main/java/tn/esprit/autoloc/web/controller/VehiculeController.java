
package tn.esprit.autoloc.web.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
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
    @GetMapping("/recherche")
    public List<VehiculeDTO> rechercherParVilleEtCategorie(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie) {
        return vehiculeService.findByAgenceVilleAndCategorie(ville, categorie);
    }
    @GetMapping("/a-releaser")
    public List<VehiculeDTO> trouverVehiculesAReleaser(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate aujourdhui) {
        return vehiculeService.trouverVehiculesAReleaser(aujourdhui);
    }
    @GetMapping("/disponibles")
    public List<VehiculeDTO> rechercherDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.rechercherVehiculesDisponibles(
                ville, categorie, dateDebut, dateFin);
    }
    @GetMapping("/statut")
    public Page<VehiculeDTO> rechercherParStatut(
            @RequestParam StatutVehicule statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return vehiculeService.findByStatut(
                statut, PageRequest.of(page, size, Sort.by("idVehicule")));
    }

    // "PUT /vehicules/{id}"
    @PutMapping("/{id}")
    public VehiculeDTO update(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeDTO dto) {

        return vehiculeService.update(id, dto);
    }
    @GetMapping("/ville")
    public List<VehiculeDTO> rechercherParVille(@RequestParam String ville) {
        return vehiculeService.findByAgenceVille(ville);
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
