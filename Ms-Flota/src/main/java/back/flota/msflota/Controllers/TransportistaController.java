package back.flota.msflota.Controllers;

import back.flota.msflota.DTOs.Tramos.TramoDTO;
import back.flota.msflota.DTOs.camion.CamionSimpleDTO;
import back.flota.msflota.DTOs.transportista.*;
import back.flota.msflota.services.TransportistaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transportistas")
public class TransportistaController {

    @Autowired
    private TransportistaService transportistaService;

    @GetMapping
    public ResponseEntity<List<TransportistaDTO>> findAll() {

        return ResponseEntity.ok(transportistaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportistaDetalleDTO> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(transportistaService.findById(id));
    }

    @GetMapping("/{id}/camiones")
    public ResponseEntity<List<CamionSimpleDTO>> getCamionesByTransportistaId(@PathVariable UUID id) {
        return ResponseEntity.ok(transportistaService.getCamionesByTransportistaId(id));
    }

    @GetMapping("/{id}/tramos")
    public ResponseEntity<List<TramoDTO>> getTramosByTransportistaId(@PathVariable UUID id) {
        return ResponseEntity.ok(transportistaService.getTramosByTransportista(id));
    }

    @PostMapping
    public ResponseEntity<TransportistaDTO> create(
            @Valid @RequestBody TransportistaCreateDTO transportista) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transportistaService.save(transportista));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransportistaDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody TransportistaUpdateDTO transportistaDetails) {
        return ResponseEntity.ok(transportistaService.update(id, transportistaDetails));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportistaDTO> partialUpdate(
            @PathVariable UUID id,
            @Valid @RequestBody TransportistaParcialUpdateDTO transportistaDetails) {
        return ResponseEntity.ok(transportistaService.partialUpdate(id, transportistaDetails));
    }

    @PatchMapping("/{id}/tramos/{idTramo}/inicio")
    public void updateTramoInicio(@PathVariable UUID id, @PathVariable UUID idTramo) {
        transportistaService.updateTramoInicio(id, idTramo);
    }

    @PatchMapping("/{id}/tramos/{idTramo}/fin")
    public void updateTramoFin(@PathVariable UUID id, @PathVariable UUID idTramo) {
        transportistaService.updateTramoFin(id, idTramo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteById(@PathVariable UUID id) {
        transportistaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}
