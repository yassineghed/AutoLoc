
package tn.esprit.autoloc.web.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.service.IPaiementService;

@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final IPaiementService paiementService;

    // GET /paiements
    @GetMapping
    public List<PaiementDTO> findAll() {
        return paiementService.findAll();
    }
    @GetMapping("/contrat")
    public List<PaiementDTO> rechercherParContrat(@RequestParam Long contratId) {
        return paiementService.rechercherParContrat(contratId);
    }
    // "GET /paiements/{id}"
    @GetMapping("/{id}")
    public PaiementDTO findById(@PathVariable Long id) {
        return paiementService.findById(id);
    }
}
