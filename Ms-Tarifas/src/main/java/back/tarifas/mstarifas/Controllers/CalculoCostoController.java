package back.tarifas.mstarifas.Controllers;

// 1. Importar DTOs y Mapper
import back.tarifas.mstarifas.DTOs.CalculoCostoCreacionDTO;
import back.tarifas.mstarifas.DTOs.CalculoCostoDTO;
import back.tarifas.mstarifas.Mappers.CalculoCostoMapper;

import back.tarifas.mstarifas.models.CalculoCosto;
import back.tarifas.mstarifas.models.TipoCalculo;
import back.tarifas.mstarifas.services.CalculoCostoService;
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
@RequestMapping("/api/calculos")
@RequiredArgsConstructor
public class CalculoCostoController {

    private static final Logger log = LoggerFactory.getLogger(CalculoCostoController.class);

    private final CalculoCostoService service;

    // 2. Inyectar el Mapper
    private final CalculoCostoMapper mapper;

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping("/estimado")
    public ResponseEntity<CalculoCostoDTO> calcularEstimado(@Valid @RequestBody CalculoCostoCreacionDTO dto) {
        log.info("Solicitud recibida para calcular costo estimado - Solicitud ID: {}", dto.getSolicitudId());
        CalculoCosto calculado = service.calculoEstimado(dto);
        log.info("Costo estimado calculado exitosamente - ID: {}", calculado.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(calculado));
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping("/real")
    public ResponseEntity<CalculoCostoDTO> calcularReal(@Valid @RequestBody CalculoCostoCreacionDTO dto) {
        log.info("Solicitud recibida para calcular costo real - Solicitud ID: {}", dto.getSolicitudId());
        CalculoCosto calculado = service.calculoTotal(dto);
        log.info("Costo real calculado exitosamente - ID: {}", calculado.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(calculado));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{idCalculo}")
    public ResponseEntity<CalculoCostoDTO> findById(@PathVariable UUID idCalculo) {
        log.info("Solicitud recibida para obtener cálculo con ID: {}", idCalculo);
        CalculoCosto calculo = service.findById(idCalculo);
        if (calculo != null) {
            log.info("Cálculo encontrado con ID: {}", idCalculo);
            // Traducir Entidad -> DTO
            return ResponseEntity.ok(mapper.toDTO(calculo));
        } else {
            log.warn("Cálculo no encontrado con ID: {}", idCalculo);
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping("/solicitud/{idSolicitud}")
    public ResponseEntity<List<CalculoCostoDTO>> findBySolicitud(@PathVariable UUID idSolicitud) {
        log.info("Solicitud recibida para obtener cálculos de solicitud: {}", idSolicitud);
        List<CalculoCosto> calculos = service.findBySolicitud(idSolicitud);
        log.info("Se encontraron {} cálculos para solicitud: {}", calculos.size(), idSolicitud);
        // Traducir Lista<Entidad> -> Lista<DTO>
        return ResponseEntity.ok(mapper.toDTOList(calculos));
    }

    // --- (Este estaba bien, TipoCalculo es un Enum) ---
    @GetMapping("/tipos-calculo")
    public ResponseEntity<List<TipoCalculo>> getTiposCalculo() {
        log.info("Solicitud recibida para obtener tipos de cálculo");
        List<TipoCalculo> tipos = service.getTiposCalculo();
        log.info("Retornando {} tipos de cálculo", tipos.size());
        return ResponseEntity.ok(tipos);
    }
}