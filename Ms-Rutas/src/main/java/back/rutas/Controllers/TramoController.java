package back.rutas.Controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.DTOs.Tramo.TramoCamionPatchDTO;
import back.rutas.DTOs.Tramo.TramoEstadoPatchDTO;
import back.rutas.Exceptions.IllegalTramoStateException;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.Tramo;
import back.rutas.Services.TramoService;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/tramos")
public class TramoController {
    @Autowired
    private TramoService tramoService;

    @Autowired
    private TramoMapper tramoMapper;

    @GetMapping("/{idTramo}")
    public ResponseEntity<?> getTramoById(@PathVariable String idTramo) {
        try {
            UUID uuid = UUID.fromString(idTramo);
            Tramo tramo = tramoService.findById(uuid);
            return ResponseEntity.ok(tramoMapper.toDTO(tramo));
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{idTramo}/estado")
    public ResponseEntity<?> updateTramoEstado(@PathVariable String idTramo, @RequestBody TramoEstadoPatchDTO data) {
        try {
            UUID uuid = UUID.fromString(idTramo);
            Tramo tramo = tramoService.updateTramoEstado(uuid, data.idNuevoEstado);
            return ResponseEntity.ok(tramoMapper.toDTO(tramo));
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{idTramo}/camion")
    public ResponseEntity<?> asignarCamionToTramo(@PathVariable String idTramo, @RequestBody TramoCamionPatchDTO data) {
        try {
            UUID tramoUuid = UUID.fromString(idTramo);
            UUID camionUuid = UUID.fromString(data.camionId);
            Tramo tramo = tramoService.asignarCamionToTramo(tramoUuid, camionUuid);
            return ResponseEntity.ok(tramoMapper.toDTO(tramo));
        }
        catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/{idTramo}/inicio")
    public ResponseEntity<?> iniciarTramo(@PathVariable String idTramo) {
        try {
            UUID uuid = UUID.fromString(idTramo);
            Tramo tramo = tramoService.iniciarTramo(uuid);
            return ResponseEntity.ok(tramoMapper.toDTO(tramo));
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        catch (IllegalArgumentException | IllegalTramoStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PatchMapping("/{idTramo}/fin")
    public ResponseEntity<?> finalizarTramo(@PathVariable String idTramo) {
        try {
            UUID uuid = UUID.fromString(idTramo);
            Tramo tramo = tramoService.finalizarTramo(uuid);
            return ResponseEntity.ok(tramoMapper.toDTO(tramo));
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        catch (IllegalArgumentException | IllegalTramoStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @DeleteMapping("/{idTramo}")
    public ResponseEntity<?> deleteTramoById(@PathVariable String idTramo) {
        try {
            UUID uuid = UUID.fromString(idTramo);
            tramoService.eliminarTramo(uuid);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            // en este caso IllegalStateException no es un error interno del servidor, se lanza si la ruta ya estaba iniciada
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
