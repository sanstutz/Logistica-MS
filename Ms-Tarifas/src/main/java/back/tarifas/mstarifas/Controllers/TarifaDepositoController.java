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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tarifas-deposito")
@RequiredArgsConstructor
public class TarifaDepositoController {

    private static final Logger log = LoggerFactory.getLogger(TarifaDepositoController.class);

    private final TarifaDepositoService service;

    // 2. Inyectar el Mapper
    private final TarifaDepositoMapper mapper;

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping
    public ResponseEntity<List<TarifaDepositoDTO>> findAll() {
        log.info("Solicitud recibida para obtener todas las tarifas de depósito");
        List<TarifaDeposito> tarifas = service.findAll();
        log.info("Retornando {} tarifas de depósito", tarifas.size());
        return ResponseEntity.ok(mapper.toDTOList(tarifas));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{id}")
    public ResponseEntity<TarifaDepositoDTO> findById(@PathVariable UUID id) {
        log.info("Solicitud recibida para obtener tarifa de depósito con ID: {}", id);
        TarifaDeposito tarifa = service.findById(id);
        if (tarifa != null) {
            log.info("Tarifa de depósito encontrada con ID: {}", id);
            return ResponseEntity.ok(mapper.toDTO(tarifa));
        } else {
            log.warn("Tarifa de depósito no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping
    public ResponseEntity<TarifaDepositoDTO> create(@Valid @RequestBody TarifaDepositoCreacionDTO dto) {
        log.info("Solicitud recibida para crear nueva tarifa de depósito para depósito ID: {}", dto.getDepositoId());
        TarifaDeposito tarifa = mapper.toEntity(dto);
        TarifaDeposito saved = service.save(tarifa);
        log.info("Tarifa de depósito creada exitosamente con ID: {}", saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    // actualiza la tarifa vigente para un depósito
    @PutMapping
    public ResponseEntity<TarifaDepositoDTO> updateVigente(@Valid @RequestBody TarifaDepositoCreacionDTO dto) {
        log.info("Solicitud recibida para actualizar tarifa vigente para depósito ID: {}", dto.getDepositoId());
        TarifaDeposito datos = mapper.toEntity(dto);
        TarifaDeposito tarifa = service.findVigenteById(datos.getDepositoId());
        TarifaDeposito updated = service.update(tarifa.getId(), datos);
        log.info("Tarifa vigente actualizada exitosamente para depósito ID: {}", dto.getDepositoId());
        return ResponseEntity.ok(mapper.toDTO(updated));
    }

    // para una tarifa en particular
    @PutMapping("/{id}")
    public ResponseEntity<TarifaDepositoDTO> update(@PathVariable UUID id, @Valid @RequestBody TarifaDepositoCreacionDTO dto) {
        log.info("Solicitud recibida para actualizar tarifa de depósito con ID: {}", id);
        TarifaDeposito datos = mapper.toEntity(dto);
        TarifaDeposito updated = service.update(id, datos);
        if (updated != null) {
            log.info("Tarifa de depósito actualizada exitosamente con ID: {}", id);
            return ResponseEntity.ok(mapper.toDTO(updated));
        } else {
            log.warn("Tarifa de depósito no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    // elimina la tarifa vigente para un depósito
    @DeleteMapping("/deposito/{id}")
    public ResponseEntity<Void> deleteByDepositoId(@PathVariable UUID id) {
        log.info("Solicitud recibida para eliminar tarifa vigente de depósito ID: {}", id);
        TarifaDeposito tarifa = service.findVigenteById(id);
        service.delete(tarifa.getId());
        log.info("Tarifa vigente eliminada exitosamente para depósito ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    // para una tarifa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Solicitud recibida para eliminar tarifa de depósito con ID: {}", id);
        service.delete(id);
        log.info("Tarifa de depósito eliminada exitosamente con ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/borrar-todas")
    public ResponseEntity<Void> deleteAll() {
        log.warn("Solicitud recibida para eliminar TODAS las tarifas de depósito");
        service.deleteAll();
        log.warn("Todas las tarifas de depósito han sido eliminadas");
        return ResponseEntity.noContent().build();
    }
}