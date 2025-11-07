package back.rutas.Controllers;

import back.rutas.DTOs.Ruta.RutaDetalleGetDTO;
import back.rutas.DTOs.Ruta.RutaEstadoPatchDto;
import back.rutas.DTOs.Ruta.RutaGetDTO;
import back.rutas.DTOs.Ruta.RutaPostDTO;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.DTOs.Tramo.TramoPostDTO;
import back.rutas.Exceptions.DuplicateTramoException;
import back.rutas.Mappers.Ruta.RutaMapper;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.Ruta;
import back.rutas.Models.Tramo;
import back.rutas.Services.RutaService;
import jakarta.persistence.EntityNotFoundException;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {
    @Autowired
    private RutaService rutaService;

    @Autowired
    private RutaMapper rutaMapper;

    @Autowired
    private TramoMapper tramoMapper;

    @GetMapping("/health-check")
    public ResponseEntity<String> healthChech() {
        return ResponseEntity.ok("Endpoint escuchando");
    }

    @GetMapping
    public List<RutaGetDTO> findAll() {
        return rutaMapper.toGetDTOList(rutaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.findById(uuid);
            RutaDetalleGetDTO dto = rutaMapper.toDetalleGetDTO(ruta);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityNotFoundException e) {
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody RutaPostDTO data) {
        try {
            UUID solicitudID = UUID.fromString(data.getSolicitudId());

            Ruta ruta = rutaService.createRuta(
                    solicitudID,
                    data.getDireccionOrigen(),
                    data.getDireccionDestino(),
                    data.getLatitudOrigen(),
                    data.getLongitudOrigen(),
                    data.getLatitudDestino(),
                    data.getLongitudDestino());
            return ResponseEntity.status(HttpStatus.CREATED).body(rutaMapper.toGetDTO(ruta));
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
            Ruta ruta = rutaService.update(uuid, UUID.fromString(data.getSolicitudId()), data.getDireccionOrigen(),
                    data.getDireccionDestino(), data.getLatitudOrigen(), data.getLongitudOrigen(), data.getLatitudDestino(),
                    data.getLongitudDestino());
            return ResponseEntity.ok(rutaMapper.toGetDTO(ruta));
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityNotFoundException e) {
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartial(@PathVariable String id, @RequestBody RutaPostDTO data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.updatePartial(uuid,
                    data.getSolicitudId() != null ? UUID.fromString(data.getSolicitudId()) : null,
                    data.getDireccionOrigen(), data.getDireccionDestino(), data.getLatitudOrigen(), data.getLongitudOrigen(),
                    data.getLatitudDestino(), data.getLongitudDestino());
            return ResponseEntity.ok(rutaMapper.toGetDTO(ruta));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityNotFoundException e) {
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> setEstado(@PathVariable String id, @RequestBody RutaEstadoPatchDto data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.setEstado(uuid, data.getId());
            return ResponseEntity.ok(rutaMapper.toGetDTO(ruta));
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityNotFoundException e) {
        } catch (EntityNotFoundException e) {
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
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/tramos")
    public ResponseEntity<?> findTramosInRutaById(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.findById(uuid);
            List<TramoGetDTO> tramos = ruta.getTramos().stream()
                    .map(tramoMapper::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tramos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityNotFoundException e) {
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/{id}/tramos")
    public ResponseEntity<?> addTramoInRutaById(@PathVariable String id, @RequestBody TramoPostDTO data) {
        try {
            UUID uuid = UUID.fromString(id);
            Tramo tramo = rutaService.addTramo(uuid, data.getOrden(), data.getTipoId(), data.getLatitudOrigen(), data.getLongitudOrigen(),
                    data.getLatitudDestino(), data.getLongitudDestino(), data.getDescripcionOrigen(), data.getDescripcionDestino(), null,
                    null);
            return ResponseEntity.status(HttpStatus.CREATED).body(tramoMapper.toDTO(tramo));
        } catch (IllegalArgumentException | DuplicateTramoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityNotFoundException e) {
        } catch (EntityNotFoundException e) {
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
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
