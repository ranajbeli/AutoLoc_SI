package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules")
public class VehiculeController {
    private final IVehiculeService service;
    private final VehiculeMapper vehiculeMapper;

    @GetMapping public List<VehiculeDto> findAll() { return vehiculeMapper.toDtoList(service.findAll()); }
    @GetMapping("/paged") public Page<VehiculeDto> findPaged(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) { return service.findPaged(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))).map(vehiculeMapper::toDto); }
    @GetMapping("/{id}") public VehiculeDto findById(@PathVariable Long id) { return vehiculeMapper.toDto(service.findById(id)); }
    @GetMapping("/disponibles") public List<VehiculeDto> available(@RequestParam String ville, @RequestParam CategorieVehicule categorie) { return vehiculeMapper.toDtoList(service.findAvailable(ville, categorie)); }
    @PostMapping public ResponseEntity<VehiculeDto> create(@Valid @RequestBody VehiculeDto value) { return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeMapper.toDto(service.create(vehiculeMapper.toEntity(value)))); }
    @PutMapping("/{id}") public VehiculeDto update(@PathVariable Long id, @Valid @RequestBody VehiculeDto value) { return vehiculeMapper.toDto(service.update(id, vehiculeMapper.toEntity(value))); }
    @PutMapping({"/desaffecte/{id}", "/{id}/desaffecter"})


    public VehiculeDto desaffecte(@PathVariable Long id) {
        return vehiculeMapper.toDto(service.desaffecte(id));
    }
    @PutMapping("/{vehiculeId}/agence/{agenceId}")
    public VehiculeDto affecterAgence(@PathVariable Long vehiculeId, @PathVariable Long agenceId) {
        return vehiculeMapper.toDto(service.affecterAgence(vehiculeId, agenceId));
    }
    @PutMapping("/{vehiculeId}/equipement/{equipementId}")
    public VehiculeDto affecterEquipement(@PathVariable Long vehiculeId, @PathVariable Long equipementId) {
        return vehiculeMapper.toDto(service.affecterEquipement(vehiculeId, equipementId));
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteById(id); }
}
