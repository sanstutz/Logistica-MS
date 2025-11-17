package back.rutas.Controllers;

import java.util.List;
import java.util.UUID;

import back.rutas.DTOs.Camiones.TransportistaDTO;
import back.rutas.DTOs.Tramo.TramoDetalleDTO;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import back.rutas.DTOs.Tramo.TramoCamionPatchDTO;
import back.rutas.Services.TramoService;

@RestController
@RequestMapping("/api/tramos")
public class TramoController {

    private static final Logger log = LoggerFactory.getLogger(TramoController.class);

    @Autowired
    private TramoService tramoService;

    @GetMapping("/{idTramo}")
    public ResponseEntity<TramoDetalleDTO> getTramoById(@PathVariable UUID idTramo) {
        log.info("GET /api/tramos/{} - Buscando tramo por ID", idTramo);
        TramoDetalleDTO tramo = tramoService.findById(idTramo);
        log.info("GET /api/tramos/{} - Tramo encontrado exitosamente", idTramo);
        return ResponseEntity.ok(tramo);
    }

    @PatchMapping("/{idTramo}/camion")
    public ResponseEntity<TramoGetDTO> asignarCamionToTramo(@PathVariable UUID idTramo,
                                                            @Valid @RequestBody TramoCamionPatchDTO data) {
        log.info("PATCH /api/tramos/{}/camion - Asignando camión {} al tramo", idTramo, data.getCamionId());
        TramoGetDTO tramo = tramoService.asignarCamionToTramo(idTramo, data);
        log.info("PATCH /api/tramos/{}/camion - Camión asignado exitosamente", idTramo);
        return ResponseEntity.ok(tramo);
    }

    @PatchMapping("/{idTramo}/inicio")
    public ResponseEntity<TramoGetDTO> iniciarTramo(@PathVariable UUID idTramo, @RequestBody TransportistaDTO data) {
        log.info("PATCH /api/tramos/{}/inicio - Iniciando tramo por transportista {}", idTramo, data.getId());
        TramoGetDTO tramo = tramoService.iniciarTramo(idTramo, data.getId());
        log.info("PATCH /api/tramos/{}/inicio - Tramo iniciado exitosamente", idTramo);
        return ResponseEntity.ok(tramo);
    }

    @PatchMapping("/{idTramo}/fin")
    public ResponseEntity<TramoGetDTO> finalizarTramo(@PathVariable UUID idTramo, @RequestBody TransportistaDTO data) {
        log.info("PATCH /api/tramos/{}/fin - Finalizando tramo por transportista {}", idTramo, data.getId());
        TramoGetDTO tramo = tramoService.finalizarTramo(idTramo, data.getId());
        log.info("PATCH /api/tramos/{}/fin - Tramo finalizado exitosamente", idTramo);
        return ResponseEntity.ok(tramo);
    }

    @GetMapping("/transportista/{id}")
    public ResponseEntity<List<TramoGetDTO>> getTramoActivoByTransportista(@PathVariable UUID id) {
        log.info("GET /api/tramos/transportista/{} - Buscando tramos del transportista", id);
        List<TramoGetDTO> tramos = tramoService.findTramoByTransportista(id);
        log.info("GET /api/tramos/transportista/{} - Se encontraron {} tramos", id, tramos.size());
        return ResponseEntity.ok(tramos);
    }
}
