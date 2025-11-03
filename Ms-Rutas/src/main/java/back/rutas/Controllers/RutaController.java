package back.rutas.Controllers;

import back.rutas.DTOs.RutaDetalleGetDTO;
import back.rutas.DTOs.RutaEstadoPatchDto;
import back.rutas.DTOs.RutaGetDTO;
import back.rutas.DTOs.RutaPostDTO;
import back.rutas.DTOs.TramoPostDTO;
import back.rutas.Exceptions.DuplicateTramoException;
import back.rutas.Exceptions.InexistentEntityException;
import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Ruta;
import back.rutas.Models.Tramo;
import back.rutas.Services.EstadoRutaService;
import back.rutas.Services.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {
    @Autowired
    private RutaService rutaService;

    @GetMapping("/health-check")
    public ResponseEntity<String> healthChech() {
        return ResponseEntity.ok("Endpoint escuchando");
    }

    @GetMapping
    public List<RutaGetDTO> findAll() {
        // HACER CON MAPPER
        return rutaService.findAll().stream().map(ruta -> new RutaGetDTO(
                ruta.getId(),
                ruta.getSolicitudId(),
                ruta.getEstado(),
                ruta.getDireccionOrigen(),
                ruta.getLatitudOrigen(),
                ruta.getLongitudOrigen(),
                ruta.getDireccionDestino(),
                ruta.getLatitudDestino(),
                ruta.getLongitudDestino(),
                ruta.getTiempoEstimado(),
                ruta.getCostoEstimado(),
                ruta.getTiempoReal(),
                ruta.getCostoReal())).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.findById(uuid);
            // HACER CON MAPPER
            RutaDetalleGetDTO dto = new RutaDetalleGetDTO(
                    ruta.getId(),
                    ruta.getSolicitudId(),
                    ruta.getEstado(),
                    ruta.getDireccionOrigen(),
                    ruta.getLatitudOrigen(),
                    ruta.getLongitudOrigen(),
                    ruta.getDireccionDestino(),
                    ruta.getLatitudDestino(),
                    ruta.getLongitudDestino(),
                    ruta.getTiempoEstimado(),
                    ruta.getCostoEstimado(),
                    ruta.getTiempoReal(),
                    ruta.getCostoReal(),
                    null /* MAPEAR ruta.getTramos() A TramoGetDTO */);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (InexistentEntityException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody RutaPostDTO data) {
        try {
            UUID solicitudID = UUID.fromString(data.solicitudId);

            Ruta ruta = rutaService.createRuta(
                    solicitudID,
                    data.direccionOrigen,
                    data.direccionDestino,
                    data.latitudOrigen,
                    data.longitudOrigen,
                    data.latitudDestino,
                    data.longitudDestino);
            // DEVOLVER DTO
            return ResponseEntity.status(HttpStatus.CREATED).body(ruta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody RutaPostDTO data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.update(uuid, UUID.fromString(data.solicitudId), data.direccionOrigen,
                    data.direccionDestino, data.latitudOrigen, data.longitudOrigen, data.latitudDestino,
                    data.longitudDestino);
            // DEVOLVER DTO
            return ResponseEntity.ok(ruta);
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (InexistentEntityException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartial(@PathVariable String id, @RequestBody RutaPostDTO data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.updatePartial(uuid,
                    data.solicitudId != null ? UUID.fromString(data.solicitudId) : null,
                    data.direccionOrigen, data.direccionDestino, data.latitudOrigen, data.longitudOrigen,
                    data.latitudDestino, data.longitudDestino);
            // DEVOLVER DTO
            return ResponseEntity.ok(ruta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (InexistentEntityException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> setEstado(@PathVariable String id, @RequestBody RutaEstadoPatchDto data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.setEstado(uuid, data.id);
            // DEVOLVER DTO
            return ResponseEntity.ok(ruta);
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (InexistentEntityException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            rutaService.deleteById(uuid);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/tramos")
    public ResponseEntity<?> findTramosInRutaById(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.findById(uuid);
            // DEVOLVER DTO
            return ResponseEntity.ok(ruta.getTramos());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (InexistentEntityException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/{id}/tramos")
    public ResponseEntity<?> addTramoInRutaById(@PathVariable String id, @RequestBody TramoPostDTO data) {
        try {
            UUID uuid = UUID.fromString(id);
            Tramo tramo = rutaService.addTramo(uuid, data.orden, data.tipoId, data.latitudOrigen, data.longitudOrigen,
                    data.latitudDestino, data.longitudDestino, data.descripcionOrigen, data.descripcionDestino, null,
                    null);
            // DEVOLVER DTO
            return ResponseEntity.status(HttpStatus.CREATED).body(tramo);
        } catch (IllegalArgumentException | DuplicateTramoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (InexistentEntityException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @DeleteMapping("/{rutaId}/tramos/{tramoId}")
    public ResponseEntity<?> removeTramoInRutaById(@PathVariable String rutaId, @PathVariable String tramoId){
        try {
            UUID rutaUuid = UUID.fromString(rutaId);
            UUID tramoUuid = UUID.fromString(tramoId);
            rutaService.removeTramo(rutaUuid, tramoUuid);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (InexistentEntityException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
