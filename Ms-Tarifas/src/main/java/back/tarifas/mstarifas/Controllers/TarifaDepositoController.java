package back.tarifas.mstarifas.Controllers;

// 1. Importar DTOs y Mapper
import back.tarifas.mstarifas.DTOs.TarifaDepositoCreacionDTO;
import back.tarifas.mstarifas.DTOs.TarifaDepositoDTO;
import back.tarifas.mstarifas.Mappers.TarifaDepositoMapper;

import back.tarifas.mstarifas.models.TarifaDeposito;
import back.tarifas.mstarifas.services.TarifaDepositoService;
import jakarta.validation.Valid; // Importar
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tarifas-deposito")
@RequiredArgsConstructor
public class TarifaDepositoController {

    private final TarifaDepositoService service;

    // 2. Inyectar el Mapper
    private final TarifaDepositoMapper mapper;

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping
    public ResponseEntity<List<TarifaDepositoDTO>> findAll() {
        List<TarifaDeposito> tarifas = service.findAll();
        return ResponseEntity.ok(mapper.toDTOList(tarifas));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{id}")
    public ResponseEntity<TarifaDepositoDTO> findById(@PathVariable UUID id) {
        TarifaDeposito tarifa = service.findById(id);
        if (tarifa != null) {
            return ResponseEntity.ok(mapper.toDTO(tarifa));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping
    public ResponseEntity<TarifaDepositoDTO> create(@Valid @RequestBody TarifaDepositoCreacionDTO dto) {
        TarifaDeposito tarifa = mapper.toEntity(dto);
        TarifaDeposito saved = service.save(tarifa);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    // actualiza la tarifa vigente para un depósito
    @PutMapping
    public ResponseEntity<TarifaDepositoDTO> updateVigente(@Valid @RequestBody TarifaDepositoCreacionDTO dto) {
        TarifaDeposito datos = mapper.toEntity(dto);
        TarifaDeposito tarifa = service.findVigenteById(datos.getDepositoId());
        TarifaDeposito updated = service.update(tarifa.getId(), datos);
        return ResponseEntity.ok(mapper.toDTO(updated));
    }

    // para una tarifa en particular
    @PutMapping("/{id}")
    public ResponseEntity<TarifaDepositoDTO> update(@PathVariable UUID id, @Valid @RequestBody TarifaDepositoCreacionDTO dto) {
        TarifaDeposito datos = mapper.toEntity(dto);
        TarifaDeposito updated = service.update(id, datos);
        if (updated != null) {
            return ResponseEntity.ok(mapper.toDTO(updated));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // elimina la tarifa vigente para un depósito
    @DeleteMapping("/deposito/{id}")
    public ResponseEntity<Void> deleteByDepositoId(@PathVariable UUID id) {
        TarifaDeposito tarifa = service.findVigenteById(id);
        service.delete(tarifa.getId());
        return ResponseEntity.noContent().build();
    }

    // para una tarifa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/borrar-todas")
    public ResponseEntity<Void> deleteAll() {
        service.deleteAll();
        return ResponseEntity.noContent().build();
    }
}