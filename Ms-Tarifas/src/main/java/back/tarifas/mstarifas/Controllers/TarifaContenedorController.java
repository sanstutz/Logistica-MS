package back.tarifas.mstarifas.Controllers;

// 1. Importar DTOs y Mapper
import back.tarifas.mstarifas.DTOs.TarifaContenedorCreacionDTO;
import back.tarifas.mstarifas.DTOs.TarifaContenedorDTO;
import back.tarifas.mstarifas.Mappers.TarifaContenedorMapper;

import back.tarifas.mstarifas.models.TarifaContenedor;
import back.tarifas.mstarifas.services.TarifaContenedorService;
import jakarta.validation.Valid; // Importar
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tarifas-contenedor")
@RequiredArgsConstructor
public class TarifaContenedorController {

    private static final Logger log = LoggerFactory.getLogger(TarifaContenedorController.class);

    private final TarifaContenedorService service;

    // 2. Inyectar el Mapper
    private final TarifaContenedorMapper mapper;

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping()
    public ResponseEntity<List<TarifaContenedorDTO>> findAll() {
        log.info("Solicitud recibida para obtener todas las tarifas de contenedor");
        List<TarifaContenedor> tarifas = service.findAll();
        log.info("Retornando {} tarifas de contenedor", tarifas.size());
        return ResponseEntity.ok(mapper.toDTOList(tarifas));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{id}")
    public ResponseEntity<TarifaContenedorDTO> findById(@PathVariable UUID id) {
        log.info("Solicitud recibida para obtener tarifa de contenedor con ID: {}", id);
        TarifaContenedor tarifa = service.findById(id);
        if (tarifa != null) {
            log.info("Tarifa de contenedor encontrada con ID: {}", id);
            return ResponseEntity.ok(mapper.toDTO(tarifa));
        } else {
            log.warn("Tarifa de contenedor no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping()
    public ResponseEntity<TarifaContenedorDTO> create(@Valid @RequestBody TarifaContenedorCreacionDTO dto) {
        log.info("Solicitud recibida para crear nueva tarifa de contenedor");
        TarifaContenedor tarifa = mapper.toEntity(dto);
        TarifaContenedor saved = service.save(tarifa);
        log.info("Tarifa de contenedor creada exitosamente con ID: {}", saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PutMapping("/{id}")
    public ResponseEntity<TarifaContenedorDTO> update(@PathVariable UUID id, @Valid @RequestBody TarifaContenedorCreacionDTO dto) {
        log.info("Solicitud recibida para actualizar tarifa de contenedor con ID: {}", id);
        TarifaContenedor datos = mapper.toEntity(dto);
        TarifaContenedor updated = service.update(id, datos);
        if (updated != null) {
            log.info("Tarifa de contenedor actualizada exitosamente con ID: {}", id);
            return ResponseEntity.ok(mapper.toDTO(updated));
        } else {
            log.warn("Tarifa de contenedor no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // --- (Este estaba bien) ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Solicitud recibida para eliminar tarifa de contenedor con ID: {}", id);
        service.delete(id);
        log.info("Tarifa de contenedor eliminada exitosamente con ID: {}", id);
        return ResponseEntity.noContent().build();
    }
}