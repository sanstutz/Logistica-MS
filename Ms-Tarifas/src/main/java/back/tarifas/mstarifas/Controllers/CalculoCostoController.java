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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/calculos")
@RequiredArgsConstructor
public class CalculoCostoController {

    private final CalculoCostoService service;

    // 2. Inyectar el Mapper
    private final CalculoCostoMapper mapper;

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping("/estimado")
    public ResponseEntity<CalculoCostoDTO> calcularEstimado(@Valid @RequestBody CalculoCostoCreacionDTO dto) {
        // 1. Traducir DTO -> Entidad
        CalculoCosto datos = mapper.toEntity(dto);
        // 2. Lógica de negocio (como estaba)
        datos.setTipoCalculo(TipoCalculo.ESTIMADO);
        // 3. Guardar Entidad
        CalculoCosto calculado = service.save(datos);
        // 4. Traducir Entidad -> DTO para respuesta
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(calculado));
    }

    // --- CORREGIDO: Acepta DTO, Devuelve DTO ---
    @PostMapping("/real")
    public ResponseEntity<CalculoCostoDTO> calcularReal(@Valid @RequestBody CalculoCostoCreacionDTO dto) {
        // 1. Traducir DTO -> Entidad
        CalculoCosto datos = mapper.toEntity(dto);
        // 2. Lógica de negocio
        datos.setTipoCalculo(TipoCalculo.TOTAL);
        // 3. Guardar Entidad
        CalculoCosto calculado = service.save(datos);
        // 4. Traducir Entidad -> DTO para respuesta
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(calculado));
    }

    // --- CORREGIDO: Devuelve DTO ---
    @GetMapping("/{idCalculo}")
    public ResponseEntity<CalculoCostoDTO> findById(@PathVariable UUID idCalculo) {
        CalculoCosto calculo = service.findById(idCalculo);
        if (calculo != null) {
            // Traducir Entidad -> DTO
            return ResponseEntity.ok(mapper.toDTO(calculo));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- CORREGIDO: Devuelve List<DTO> ---
    @GetMapping("/solicitud/{idSolicitud}")
    public ResponseEntity<List<CalculoCostoDTO>> findBySolicitud(@PathVariable UUID idSolicitud) {
        List<CalculoCosto> calculos = service.findBySolicitud(idSolicitud);
        // Traducir Lista<Entidad> -> Lista<DTO>
        return ResponseEntity.ok(mapper.toDTOList(calculos));
    }

    // --- (Este estaba bien, TipoCalculo es un Enum) ---
    @GetMapping("/tipos-calculo")
    public ResponseEntity<List<TipoCalculo>> getTiposCalculo() {
        return ResponseEntity.ok(service.getTiposCalculo());
    }
}