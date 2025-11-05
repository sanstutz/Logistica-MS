package back.tarifas.mstarifas.Controllers;

// 1. Importar DTOs y Mapper
import back.tarifas.mstarifas.DTOs.ConfiguracionGlobalCreacionDTO;
import back.tarifas.mstarifas.DTOs.ConfiguracionGlobalDTO;
import back.tarifas.mstarifas.Mappers.ConfiguracionGlobalMapper;

import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import back.tarifas.mstarifas.services.ConfiguracionGlobalService;
import jakarta.validation.Valid; // Importar
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/configuracion-global")
@RequiredArgsConstructor
public class ConfiguracionGlobalController {

    private final ConfiguracionGlobalService service;

    // 2. Inyectar el Mapper
    private final ConfiguracionGlobalMapper mapper;

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping("/")
    public ResponseEntity<List<ConfiguracionGlobalDTO>> findAll() {
        List<ConfiguracionGlobal> configuracionGlobals = service.findAll();
        // Traducir Entidad -> DTO
        return ResponseEntity.ok().body(mapper.toDTOList(configuracionGlobals));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{clave}")
    public ResponseEntity<ConfiguracionGlobalDTO> findByClave(@PathVariable String clave) {
        ConfiguracionGlobal config = service.findByClave(clave);
        if (config != null) {
            // Traducir Entidad -> DTO
            return ResponseEntity.ok(mapper.toDTO(config));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping("/")
    public ResponseEntity<ConfiguracionGlobalDTO> create(@Valid @RequestBody ConfiguracionGlobalCreacionDTO dto) {
        ConfiguracionGlobal config = mapper.toEntity(dto);
        ConfiguracionGlobal savedConfig = service.save(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(savedConfig));
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PutMapping("/{id}")
    public ResponseEntity<ConfiguracionGlobalDTO> update(@PathVariable UUID id, @Valid @RequestBody ConfiguracionGlobalCreacionDTO dto) {
        ConfiguracionGlobal datos = mapper.toEntity(dto);
        ConfiguracionGlobal updatedConfig = service.update(id, datos);
        if (updatedConfig != null) {
            return ResponseEntity.ok(mapper.toDTO(updatedConfig));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- (Este estaba bien) ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}