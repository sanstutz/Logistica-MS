package back.tarifas.mstarifas.Controllers;

import back.tarifas.mstarifas.models.CalculoCosto;
import back.tarifas.mstarifas.models.TipoCalculo;
import back.tarifas.mstarifas.services.CalculoCostoService;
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

    // Cálculo estimado
    @PostMapping("/estimado")
    public ResponseEntity<CalculoCosto> calcularEstimado(@RequestBody CalculoCosto datos) {
        datos.setTipoCalculo(TipoCalculo.ESTIMADO);
        CalculoCosto calculado = service.save(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(calculado);
    }

    // Cálculo real
    @PostMapping("/real")
    public ResponseEntity<CalculoCosto> calcularReal(@RequestBody CalculoCosto datos) {
        datos.setTipoCalculo(TipoCalculo.TOTAL);
        CalculoCosto calculado = service.save(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(calculado);
    }

    // Obtener cálculo por ID
    @GetMapping("/{idCalculo}")
    public ResponseEntity<CalculoCosto> findById(@PathVariable UUID idCalculo) {
        CalculoCosto calculo = service.findById(idCalculo);
        if (calculo != null) {
            return ResponseEntity.ok(calculo);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Obtener cálculos por solicitud
    @GetMapping("/solicitud/{idSolicitud}")
    public ResponseEntity<List<CalculoCosto>> findBySolicitud(@PathVariable UUID idSolicitud) {
        List<CalculoCosto> calculos = service.findBySolicitud(idSolicitud);
        return ResponseEntity.ok(calculos);
    }

    // Obtener tipos de cálculo
    @GetMapping("/tipos-calculo")
    public ResponseEntity<List<TipoCalculo>> getTiposCalculo() {
        return ResponseEntity.ok(service.getTiposCalculo());
    }
}