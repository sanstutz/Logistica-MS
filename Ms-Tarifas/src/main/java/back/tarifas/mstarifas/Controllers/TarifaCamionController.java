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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tarifas-camion")
@RequiredArgsConstructor
public class TarifaCamionController {

    private final TarifaCamionService service;

    // 2. Inyectar el Mapper (¡@RequiredArgsConstructor lo hace por ti!)
    private final TarifaCamionMapper mapper;

    // --- CORREGIDO: Devuelve List<TarifaCamionDTO> ---
    @GetMapping("/")
    public ResponseEntity<List<TarifaCamionDTO>> findAll() {
        // 1. El servicio devuelve Entidades
        List<TarifaCamion> tarifas = service.findAll();
        // 2. El Mapper traduce a DTOs
        return ResponseEntity.ok(mapper.toDTOList(tarifas));
    }

    // --- CORREGIDO: Devuelve TarifaCamionDTO ---
    @GetMapping("/{id}")
    public ResponseEntity<TarifaCamionDTO> findById(@PathVariable UUID id) {
        TarifaCamion tarifa = service.findById(id);
        if (tarifa != null) {
            // 2. El Mapper traduce a DTO
            return ResponseEntity.ok(mapper.toDTO(tarifa));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Acepta TarifaCamionCreacionDTO ---
    @PostMapping("/")
    public ResponseEntity<TarifaCamionDTO> create(@Valid @RequestBody TarifaCamionCreacionDTO dto) {
        // 1. El Mapper traduce DTO -> Entidad
        TarifaCamion tarifa = mapper.toEntity(dto);
        // 2. El Servicio guarda la Entidad
        TarifaCamion saved = service.save(tarifa);
        // 3. El Mapper traduce Entidad -> DTO para la respuesta
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    // --- CORREGIDO: Acepta TarifaCamionCreacionDTO ---
    // (Reutilizamos el DTO de creación para la actualización)
    @PutMapping("/{id}")
    public ResponseEntity<TarifaCamionDTO> update(@PathVariable UUID id, @Valid @RequestBody TarifaCamionCreacionDTO dto) {
        // 1. El Mapper traduce DTO -> Entidad
        TarifaCamion tarifaDatos = mapper.toEntity(dto);
        // 2. El Servicio (que tiene la lógica de buscar por ID) actualiza
        TarifaCamion updated = service.update(id, tarifaDatos);

        if (updated != null) {
            // 3. El Mapper traduce Entidad -> DTO para la respuesta
            return ResponseEntity.ok(mapper.toDTO(updated));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- (Este ya estaba bien) ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}