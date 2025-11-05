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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tarifas-contenedor")
@RequiredArgsConstructor
public class TarifaContenedorController {

    private final TarifaContenedorService service;

    // 2. Inyectar el Mapper
    private final TarifaContenedorMapper mapper;

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping("/")
    public ResponseEntity<List<TarifaContenedorDTO>> findAll() {
        List<TarifaContenedor> tarifas = service.findAll();
        return ResponseEntity.ok(mapper.toDTOList(tarifas));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{id}")
    public ResponseEntity<TarifaContenedorDTO> findById(@PathVariable UUID id) {
        TarifaContenedor tarifa = service.findById(id);
        if (tarifa != null) {
            return ResponseEntity.ok(mapper.toDTO(tarifa));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping("/")
    public ResponseEntity<TarifaContenedorDTO> create(@Valid @RequestBody TarifaContenedorCreacionDTO dto) {
        TarifaContenedor tarifa = mapper.toEntity(dto);
        TarifaContenedor saved = service.save(tarifa);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PutMapping("/{id}")
    public ResponseEntity<TarifaContenedorDTO> update(@PathVariable UUID id, @Valid @RequestBody TarifaContenedorCreacionDTO dto) {
        TarifaContenedor datos = mapper.toEntity(dto);
        TarifaContenedor updated = service.update(id, datos);
        if (updated != null) {
            return ResponseEntity.ok(mapper.toDTO(updated));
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