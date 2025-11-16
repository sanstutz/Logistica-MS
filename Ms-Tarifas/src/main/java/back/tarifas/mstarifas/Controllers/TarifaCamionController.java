package back.tarifas.mstarifas.Controllers;

// 1. Importar los DTOs y el Mapper
import back.tarifas.mstarifas.DTOs.TarifaCamionCreacionDTO;
import back.tarifas.mstarifas.DTOs.TarifaCamionDTO;
import back.tarifas.mstarifas.Mappers.TarifaCamionMapper;

import back.tarifas.mstarifas.models.TarifaCamion;
import back.tarifas.mstarifas.services.TarifaCamionService;
import jakarta.validation.Valid; // Para activar las validaciones
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tarifas-camion")
@RequiredArgsConstructor
public class TarifaCamionController {

    private static final Logger log = LoggerFactory.getLogger(TarifaCamionController.class);

    private final TarifaCamionService service;

    // 2. Inyectar el Mapper (¡@RequiredArgsConstructor lo hace por ti!)
    private final TarifaCamionMapper mapper;

    // --- CORREGIDO: Devuelve List<TarifaCamionDTO> ---
    @GetMapping
    public ResponseEntity<List<TarifaCamionDTO>> findAll() {
        log.info("Solicitud recibida para obtener todas las tarifas de camión");
        // 1. El servicio devuelve Entidades
        List<TarifaCamion> tarifas = service.findAll();
        log.info("Retornando {} tarifas de camión", tarifas.size());
        // 2. El Mapper traduce a DTOs
        return ResponseEntity.ok(mapper.toDTOList(tarifas));
    }

    // --- CORREGIDO: Devuelve TarifaCamionDTO ---
    @GetMapping("/{id}")
    public ResponseEntity<TarifaCamionDTO> findById(@PathVariable UUID id) {
        log.info("Solicitud recibida para obtener tarifa de camión con ID: {}", id);
        TarifaCamion tarifa = service.findById(id);
        if (tarifa != null) {
            log.info("Tarifa de camión encontrada con ID: {}", id);
            // 2. El Mapper traduce a DTO
            return ResponseEntity.ok(mapper.toDTO(tarifa));
        } else {
            log.warn("Tarifa de camión no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Acepta TarifaCamionCreacionDTO ---
    @PostMapping
    public ResponseEntity<TarifaCamionDTO> create(@Valid @RequestBody TarifaCamionCreacionDTO dto) {
        log.info("Solicitud recibida para crear nueva tarifa de camión para camión ID: {}", dto.getCamionId());
        // 1. El Mapper traduce DTO -> Entidad
        TarifaCamion tarifa = mapper.toEntity(dto);
        // 2. El Servicio guarda la Entidad
        TarifaCamion saved = service.save(tarifa);
        log.info("Tarifa de camión creada exitosamente con ID: {}", saved.getId());
        // 3. El Mapper traduce Entidad -> DTO para la respuesta
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    // actualiza la tarifa vigente para un camión
    @PutMapping
    public ResponseEntity<TarifaCamionDTO> updateVigente(@Valid @RequestBody TarifaCamionCreacionDTO dto) {
        log.info("Solicitud recibida para actualizar tarifa vigente para camión ID: {}", dto.getCamionId());
        TarifaCamion datos = mapper.toEntity(dto);
        TarifaCamion vigente = service.getVigenteById(dto.getCamionId());
        TarifaCamion updated = service.update(vigente.getId(), datos);
        log.info("Tarifa vigente actualizada exitosamente para camión ID: {}", dto.getCamionId());
        return ResponseEntity.ok(mapper.toDTO(updated));
    }

    // --- CORREGIDO: Acepta TarifaCamionCreacionDTO ---
    @PutMapping("/{id}")
    public ResponseEntity<TarifaCamionDTO> update(@PathVariable UUID id, @Valid @RequestBody TarifaCamionCreacionDTO dto) {
        log.info("Solicitud recibida para actualizar tarifa de camión con ID: {}", id);
        // 1. El Mapper traduce DTO -> Entidad
        TarifaCamion tarifaDatos = mapper.toEntity(dto);
        // 2. El Servicio (que tiene la lógica de buscar por ID) actualiza
        TarifaCamion updated = service.update(id, tarifaDatos);

        if (updated != null) {
            log.info("Tarifa de camión actualizada exitosamente con ID: {}", id);
            // 3. El Mapper traduce Entidad -> DTO para la respuesta
            return ResponseEntity.ok(mapper.toDTO(updated));
        } else {
            log.warn("Tarifa de camión no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // elimina la tarifa vigente para un camión
    @DeleteMapping("/camion/{id}")
    public ResponseEntity<Void> deleteByCamionId(@PathVariable UUID id) {
        log.info("Solicitud recibida para eliminar tarifa vigente de camión ID: {}", id);
        TarifaCamion tarifa = service.getVigenteById(id);
        service.deleteById(tarifa.getId());
        log.info("Tarifa vigente eliminada exitosamente para camión ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    // --- (Este ya estaba bien) ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Solicitud recibida para eliminar tarifa de camión con ID: {}", id);
        service.deleteById(id);
        log.info("Tarifa de camión eliminada exitosamente con ID: {}", id);
        return ResponseEntity.noContent().build();
    }
}