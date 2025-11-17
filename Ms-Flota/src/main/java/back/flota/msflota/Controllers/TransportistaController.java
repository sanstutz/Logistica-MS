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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transportistas")
public class TransportistaController {
    private static final Logger logger = LoggerFactory.getLogger(TransportistaController.class);

    @Autowired
    private TransportistaService transportistaService;

    @GetMapping
    public ResponseEntity<List<TransportistaDTO>> findAll() {
        logger.info("GET /api/transportistas - Solicitud para obtener todos los transportistas");
        ResponseEntity<List<TransportistaDTO>> response = ResponseEntity.ok(transportistaService.findAll());
        logger.info("GET /api/transportistas - Respuesta exitosa con {} transportistas", response.getBody().size());
        return response;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportistaDetalleDTO> findById(@PathVariable UUID id) {
        logger.info("GET /api/transportistas/{} - Solicitud para obtener transportista por ID", id);
        ResponseEntity<TransportistaDetalleDTO> response = ResponseEntity.ok(transportistaService.findById(id));
        logger.info("GET /api/transportistas/{} - Respuesta exitosa", id);
        return response;
    }

    @GetMapping("/{id}/camiones")
    public ResponseEntity<List<CamionSimpleDTO>> getCamionesByTransportistaId(@PathVariable UUID id) {
        logger.info("GET /api/transportistas/{}/camiones - Solicitud para obtener camiones del transportista", id);
        ResponseEntity<List<CamionSimpleDTO>> response = ResponseEntity.ok(transportistaService.getCamionesByTransportistaId(id));
        logger.info("GET /api/transportistas/{}/camiones - Respuesta exitosa con {} camiones", id, response.getBody().size());
        return response;
    }

    @GetMapping("/{id}/tramos")
    public ResponseEntity<List<TramoDTO>> getTramosByTransportistaId(@PathVariable UUID id) {
        logger.info("GET /api/transportistas/{}/tramos - Solicitud para obtener tramos del transportista", id);
        ResponseEntity<List<TramoDTO>> response = ResponseEntity.ok(transportistaService.getTramosByTransportista(id));
        logger.info("GET /api/transportistas/{}/tramos - Respuesta exitosa", id);
        return response;
    }

    @PostMapping
    public ResponseEntity<TransportistaDTO> create(
            @Valid @RequestBody TransportistaCreateDTO transportista) {
        logger.info("POST /api/transportistas - Solicitud para crear nuevo transportista con DNI: {}", transportista.getDni());
        ResponseEntity<TransportistaDTO> response = ResponseEntity.status(HttpStatus.CREATED).body(transportistaService.save(transportista));
        logger.info("POST /api/transportistas - Transportista creado exitosamente con ID: {}", response.getBody().getId());
        return response;
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransportistaDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody TransportistaUpdateDTO transportistaDetails) {
        logger.info("PUT /api/transportistas/{} - Solicitud para actualizar completamente transportista", id);
        ResponseEntity<TransportistaDTO> response = ResponseEntity.ok(transportistaService.update(id, transportistaDetails));
        logger.info("PUT /api/transportistas/{} - Transportista actualizado exitosamente", id);
        return response;
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportistaDTO> partialUpdate(
            @PathVariable UUID id,
            @Valid @RequestBody TransportistaParcialUpdateDTO transportistaDetails) {
        logger.info("PATCH /api/transportistas/{} - Solicitud para actualizar parcialmente transportista", id);
        ResponseEntity<TransportistaDTO> response = ResponseEntity.ok(transportistaService.partialUpdate(id, transportistaDetails));
        logger.info("PATCH /api/transportistas/{} - Transportista actualizado parcialmente exitosamente", id);
        return response;
    }

    @PatchMapping("/{id}/tramos/{idTramo}/inicio")
    public void updateTramoInicio(@PathVariable UUID id, @PathVariable UUID idTramo) {
        logger.info("PATCH /api/transportistas/{}/tramos/{}/inicio - Solicitud para actualizar inicio de tramo", id, idTramo);
        transportistaService.updateTramoInicio(id, idTramo);
        logger.info("PATCH /api/transportistas/{}/tramos/{}/inicio - Inicio de tramo actualizado exitosamente", id, idTramo);
    }

    @PatchMapping("/{id}/tramos/{idTramo}/fin")
    public void updateTramoFin(@PathVariable UUID id, @PathVariable UUID idTramo) {
        logger.info("PATCH /api/transportistas/{}/tramos/{}/fin - Solicitud para actualizar fin de tramo", id, idTramo);
        transportistaService.updateTramoFin(id, idTramo);
        logger.info("PATCH /api/transportistas/{}/tramos/{}/fin - Fin de tramo actualizado exitosamente", id, idTramo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteById(@PathVariable UUID id) {
        logger.info("DELETE /api/transportistas/{} - Solicitud para eliminar transportista", id);
        transportistaService.deleteById(id);
        logger.info("DELETE /api/transportistas/{} - Transportista eliminado exitosamente", id);
        return ResponseEntity.noContent().build();
    }

}
