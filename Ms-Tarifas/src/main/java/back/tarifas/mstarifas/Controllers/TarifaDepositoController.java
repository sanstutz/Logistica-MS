package back.tarifas.mstarifas.Controllers;


import back.tarifas.mstarifas.models.TarifaDeposito;
import back.tarifas.mstarifas.services.TarifaDepositoService;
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

    @GetMapping("/")
    public ResponseEntity<List<TarifaDeposito>> findAll() {
        List<TarifaDeposito> tarifas = service.findAll();
        return ResponseEntity.ok(tarifas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TarifaDeposito> findById(@PathVariable UUID id) {
        TarifaDeposito tarifa = service.findById(id);
        if (tarifa != null) {
            return ResponseEntity.ok(tarifa);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/")
    public ResponseEntity<TarifaDeposito> create(@RequestBody TarifaDeposito tarifa) {
        TarifaDeposito saved = service.save(tarifa);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TarifaDeposito> update(@PathVariable UUID id, @RequestBody TarifaDeposito datos) {
        TarifaDeposito updated = service.update(id, datos);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}