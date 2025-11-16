package back.flota.msflota.Controllers;

import back.flota.msflota.DTOs.camion.*;
import back.flota.msflota.services.CamionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/camiones")
public class CamionController {
    @Autowired
    private CamionService camionService;

    @GetMapping
    public ResponseEntity<List<CamionDTO>> findAll() {

        return ResponseEntity.ok(camionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CamionDetalleDTO> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(camionService.findById(id));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<CamionDTO>> findDisponibles() {
        return ResponseEntity.ok(camionService.findDisponibles());
    }

    @PostMapping
    public ResponseEntity<CamionDTO> save(
            @Valid @RequestBody CamionCreateDTO camion) {

        return ResponseEntity.status(HttpStatus.CREATED).body(camionService.save(camion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CamionDTO> update(@PathVariable UUID id,
                            @Valid @RequestBody CamionCreateDTO camionDetails) {
        return ResponseEntity.ok(camionService.update(id, camionDetails));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CamionDTO> partialUpdate(@PathVariable UUID id,
                                                   @Valid @RequestBody CamionPartialUpdateDTO camionDetails) {
        return ResponseEntity.ok(camionService.partialUpdate(id, camionDetails));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<CamionDTO> updateEstado(@PathVariable UUID id,
                                                  @Valid @RequestBody EstadoCamionUpdateDTO estado) {
        return ResponseEntity.ok(camionService.updateEstado(id, estado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Objects> deleteById(@PathVariable UUID id) {

        camionService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/asignacion")
    public ResponseEntity<CamionDTO> asignarTramo(@PathVariable UUID id,
                                                  @RequestParam(required = true) double volumen,
                                                  @RequestParam(required = true) double peso) {
        return ResponseEntity.ok(camionService.asignarATramo(id, volumen, peso));
    }

    @PatchMapping("/{id}/fin-tramo")
    public ResponseEntity<CamionDTO> liberarDeTramo(@PathVariable UUID id) {
        return ResponseEntity.ok(camionService.liberarDeTramo(id));
    }
}
