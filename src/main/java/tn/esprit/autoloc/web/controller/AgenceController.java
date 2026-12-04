package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agences")
public class AgenceController {
    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @GetMapping
    @Operation(summary = "Lister les agences")
    public List<AgenceDto> findAll() { return agenceMapper.toDtoList(agenceService.findAll()); }

    @GetMapping("/{id}")
    public AgenceDto findById(@PathVariable Long id) { return agenceMapper.toDto(agenceService.findById(id)); }

    @GetMapping("/{id}/simuler")
    @Operation(summary = "Simuler le tarif des véhicules d'une agence")
    public String simuler(@PathVariable Long id,
                          @RequestParam @Min(1) int jours,
                          @RequestParam VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);
        return agenceService.simuler(agence, jours, offre);
    }

    @PostMapping
    public ResponseEntity<AgenceDto> create(@Valid @RequestBody AgenceDto agence) {
        Agence created = agenceService.create(agenceMapper.toEntity(agence));
        return ResponseEntity.status(HttpStatus.CREATED).body(agenceMapper.toDto(created));
    }

    @PutMapping("/{id}")
    public AgenceDto update(@PathVariable Long id, @Valid @RequestBody AgenceDto agence) {
        return agenceMapper.toDto(agenceService.update(id, agenceMapper.toEntity(agence)));
    }

    @PutMapping("/{id}/employes")
    public AgenceDto ajouterEmployes(@PathVariable Long id,
                                  @Valid @RequestBody Agence agence) {
        return agenceMapper.toDto(agenceService.ajouterEmployes(id, agence));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (agenceService.hasVehicules(id)) {
            throw new IllegalArgumentException("Désaffectez les véhicules avant de supprimer l'agence.");
        }
        agenceService.deleteById(id);
    }
}
