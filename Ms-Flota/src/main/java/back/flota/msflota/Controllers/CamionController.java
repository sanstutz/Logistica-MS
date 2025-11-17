package back.flota.msflota.Controllers;

import back.flota.msflota.DTOs.camion.*;
import back.flota.msflota.services.CamionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/camiones")
public class CamionController {
    private static final Logger logger = LoggerFactory.getLogger(CamionController.class);

    @Autowired
    private CamionService camionService;

    @GetMapping
    public ResponseEntity<List<CamionDTO>> findAll() {
        logger.info("GET /api/camiones - Solicitud para obtener todos los camiones");
        ResponseEntity<List<CamionDTO>> response = ResponseEntity.ok(camionService.findAll());
        logger.info("GET /api/camiones - Respuesta exitosa con {} camiones", response.getBody().size());
        return response;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CamionDetalleDTO> findById(@PathVariable UUID id) {
        logger.info("GET /api/camiones/{} - Solicitud para obtener camion por ID", id);
        ResponseEntity<CamionDetalleDTO> response = ResponseEntity.ok(camionService.findById(id));
        logger.info("GET /api/camiones/{} - Respuesta exitosa", id);
        return response;
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<CamionDTO>> findDisponibles() {
        logger.info("GET /api/camiones/disponibles - Solicitud para obtener camiones disponibles");
        ResponseEntity<List<CamionDTO>> response = ResponseEntity.ok(camionService.findDisponibles());
        logger.info("GET /api/camiones/disponibles - Respuesta exitosa con {} camiones disponibles", response.getBody().size());
        return response;
    }

    @PostMapping
    public ResponseEntity<CamionDTO> save(
            @Valid @RequestBody CamionCreateDTO camion) {
        logger.info("POST /api/camiones - Solicitud para crear nuevo camion con dominio: {}", camion.getDominio());
        ResponseEntity<CamionDTO> response = ResponseEntity.status(HttpStatus.CREATED).body(camionService.save(camion));
        logger.info("POST /api/camiones - Camion creado exitosamente con ID: {}", response.getBody().getId());
        return response;
    }

    @PutMapping("/{id}")
    public ResponseEntity<CamionDTO> update(@PathVariable UUID id,
                            @Valid @RequestBody CamionCreateDTO camionDetails) {
        logger.info("PUT /api/camiones/{} - Solicitud para actualizar completamente camion", id);
        ResponseEntity<CamionDTO> response = ResponseEntity.ok(camionService.update(id, camionDetails));
        logger.info("PUT /api/camiones/{} - Camion actualizado exitosamente", id);
        return response;
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CamionDTO> partialUpdate(@PathVariable UUID id,
                                                   @Valid @RequestBody CamionPartialUpdateDTO camionDetails) {
        logger.info("PATCH /api/camiones/{} - Solicitud para actualizar parcialmente camion", id);
        ResponseEntity<CamionDTO> response = ResponseEntity.ok(camionService.partialUpdate(id, camionDetails));
        logger.info("PATCH /api/camiones/{} - Camion actualizado parcialmente exitosamente", id);
        return response;
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<CamionDTO> updateEstado(@PathVariable UUID id,
                                                  @Valid @RequestBody EstadoCamionUpdateDTO estado) {
        logger.info("PATCH /api/camiones/{}/estado - Solicitud para actualizar estado del camion a: {}", id, estado.getEstado());
        ResponseEntity<CamionDTO> response = ResponseEntity.ok(camionService.updateEstado(id, estado));
        logger.info("PATCH /api/camiones/{}/estado - Estado actualizado exitosamente", id);
        return response;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Objects> deleteById(@PathVariable UUID id) {
        logger.info("DELETE /api/camiones/{} - Solicitud para eliminar camion", id);
        camionService.deleteById(id);
        logger.info("DELETE /api/camiones/{} - Camion eliminado exitosamente", id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/asignacion")
    public ResponseEntity<CamionDTO> asignarTramo(@PathVariable UUID id,
                                                  @RequestParam(required = true) double volumen,
                                                  @RequestParam(required = true) double peso) {
        logger.info("PATCH /api/camiones/{}/asignacion - Solicitud para asignar camion a tramo con volumen: {} y peso: {}", id, volumen, peso);
        ResponseEntity<CamionDTO> response = ResponseEntity.ok(camionService.asignarATramo(id, volumen, peso));
        logger.info("PATCH /api/camiones/{}/asignacion - Camion asignado exitosamente a tramo", id);
        return response;
    }

    @PatchMapping("/{id}/fin-tramo")
    public ResponseEntity<CamionDTO> liberarDeTramo(@PathVariable UUID id) {
        logger.info("PATCH /api/camiones/{}/fin-tramo - Solicitud para liberar camion de tramo", id);
        ResponseEntity<CamionDTO> response = ResponseEntity.ok(camionService.liberarDeTramo(id));
        logger.info("PATCH /api/camiones/{}/fin-tramo - Camion liberado exitosamente de tramo", id);
        return response;
    }
}
