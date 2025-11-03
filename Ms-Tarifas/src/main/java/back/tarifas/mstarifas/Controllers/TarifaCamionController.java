package back.tarifas.mstarifas.Controllers;

import back.tarifas.mstarifas.models.TarifaCamion;
import back.tarifas.mstarifas.services.TarifaCamionService;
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

    @GetMapping("/")
    public ResponseEntity<List<TarifaCamion>> findAll() {
        List<TarifaCamion> tarifas = service.findAll();
        return ResponseEntity.ok(tarifas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TarifaCamion> findById(@PathVariable UUID id) {
        TarifaCamion tarifa = service.findById(id);
        if (tarifa != null) {
            return ResponseEntity.ok(tarifa);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/")
    public ResponseEntity<TarifaCamion> create(@RequestBody TarifaCamion tarifa) {
        TarifaCamion saved = service.save(tarifa);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TarifaCamion> update(@PathVariable UUID id, @RequestBody TarifaCamion datos) {
        TarifaCamion updated = service.update(id, datos);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}