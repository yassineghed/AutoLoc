
package tn.esprit.autoloc.web.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.service.IClientService;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final IClientService clientService;

    // GET /clients
    @GetMapping
    public List<ClientDTO> findAll() {
        return clientService.findAll();
    }

    // "GET /clients/{id}"
    @GetMapping("/{id}")
    public ClientDTO findById(@PathVariable Long id) {
        return clientService.findById(id);
    }

    // POST /clients
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDTO create(
            @Valid @RequestBody ClientDTO dto) {

        return clientService.create(dto);
    }
    @GetMapping("/recherche")
    public List<ClientDTO> rechercherParNom(@RequestParam String nom) {
        return clientService.rechercherParNom(nom);
    }

    // "PUT /clients/{id}"
    @PutMapping("/{id}")
    public ClientDTO update(
            @PathVariable Long id,
            @Valid @RequestBody ClientDTO dto) {

        return clientService.update(id, dto);
    }

    // "DELETE /clients/{id}"
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        clientService.deleteById(id);
    }
}
