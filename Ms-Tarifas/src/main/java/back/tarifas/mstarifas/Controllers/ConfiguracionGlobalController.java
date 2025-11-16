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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/configuracion-global")
@RequiredArgsConstructor
public class ConfiguracionGlobalController {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionGlobalController.class);

    private final ConfiguracionGlobalService service;

    // 2. Inyectar el Mapper
    private final ConfiguracionGlobalMapper mapper;

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping("/")
    public ResponseEntity<List<ConfiguracionGlobalDTO>> findAll() {
        log.info("Solicitud recibida para obtener todas las configuraciones globales");
        List<ConfiguracionGlobal> configuracionGlobals = service.findAll();
        log.info("Retornando {} configuraciones globales", configuracionGlobals.size());
        // Traducir Entidad -> DTO
        return ResponseEntity.ok().body(mapper.toDTOList(configuracionGlobals));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{clave}")
    public ResponseEntity<List<ConfiguracionGlobalDTO>> findByClave(@PathVariable String clave) {
        log.info("Solicitud recibida para obtener configuración con clave: {}", clave);
        List<ConfiguracionGlobal> config = service.findByClave(clave);
        log.info("Se encontraron {} configuraciones con clave: {}", config.size(), clave);
        return ResponseEntity.ok(mapper.toDTOList(config));
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping("/")
    public ResponseEntity<ConfiguracionGlobalDTO> create(@Valid @RequestBody ConfiguracionGlobalCreacionDTO dto) {
        log.info("Solicitud recibida para crear nueva configuración global con clave: {}", dto.getClave());
        ConfiguracionGlobal config = mapper.toEntity(dto);
        ConfiguracionGlobal savedConfig = service.save(config);
        log.info("Configuración global creada exitosamente con ID: {}", savedConfig.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(savedConfig));
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PutMapping("/{id}")
    public ResponseEntity<ConfiguracionGlobalDTO> update(@PathVariable UUID id, @Valid @RequestBody ConfiguracionGlobalCreacionDTO dto) {
        log.info("Solicitud recibida para actualizar configuración global con ID: {}", id);
        ConfiguracionGlobal datos = mapper.toEntity(dto);
        ConfiguracionGlobal updatedConfig = service.update(id, datos);
        if (updatedConfig != null) {
            log.info("Configuración global actualizada exitosamente con ID: {}", id);
            return ResponseEntity.ok(mapper.toDTO(updatedConfig));
        } else {
            log.warn("Configuración global no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // --- (Este estaba bien) ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Solicitud recibida para eliminar configuración global con ID: {}", id);
        service.delete(id);
        log.info("Configuración global eliminada exitosamente con ID: {}", id);
        return ResponseEntity.noContent().build();
    }
}