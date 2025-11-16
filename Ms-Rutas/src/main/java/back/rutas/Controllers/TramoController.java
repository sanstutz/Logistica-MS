package back.rutas.Controllers;

import java.util.List;
import java.util.UUID;

import back.rutas.DTOs.Tramo.TramoDetalleDTO;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.DTOs.Tramo.TramoCamionPatchDTO;
import back.rutas.Services.TramoService;

@RestController
@RequestMapping("/api/tramos")
public class TramoController {
    @Autowired
    private TramoService tramoService;

    @GetMapping("/{idTramo}")
    public ResponseEntity<TramoDetalleDTO> getTramoById(@PathVariable UUID idTramo) {
        return ResponseEntity.ok(tramoService.findById(idTramo));
    }

    @PatchMapping("/{idTramo}/camion")
    public ResponseEntity<TramoGetDTO> asignarCamionToTramo(@PathVariable UUID idTramo,
                                                            @Valid @RequestBody TramoCamionPatchDTO data) {
        return ResponseEntity.ok(tramoService.asignarCamionToTramo(idTramo, data));
    }

    @PatchMapping("/{idTramo}/inicio")
    public ResponseEntity<TramoGetDTO> iniciarTramo(@PathVariable UUID idTramo) {
        return ResponseEntity.ok(tramoService.iniciarTramo(idTramo));
    }

    @PatchMapping("/{idTramo}/fin")
    public ResponseEntity<TramoGetDTO> finalizarTramo(@PathVariable UUID idTramo) {
        return ResponseEntity.ok(tramoService.finalizarTramo(idTramo));
    }

    @GetMapping("/transportista/{id}")
    public ResponseEntity<List<TramoGetDTO>> getTramoActivoByTransportista(@PathVariable UUID id) {
        return ResponseEntity.ok(tramoService.findTramoByTransportista(id));
    }
}
