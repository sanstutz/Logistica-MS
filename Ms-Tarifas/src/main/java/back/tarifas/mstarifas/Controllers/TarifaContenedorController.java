package back.tarifas.mstarifas.Controllers;

import back.tarifas.mstarifas.models.TarifaContenedor;
import back.tarifas.mstarifas.services.TarifaContenedorService;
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

    @GetMapping("/")
    public ResponseEntity<List<TarifaContenedor>> findAll() {
        List<TarifaContenedor> tarifas = service.findAll();
        return ResponseEntity.ok(tarifas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TarifaContenedor> findById(@PathVariable UUID id) {
        TarifaContenedor tarifa = service.findById(id);
        if (tarifa != null) {
            return ResponseEntity.ok(tarifa);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/")
    public ResponseEntity<TarifaContenedor> create(@RequestBody TarifaContenedor tarifa) {
        TarifaContenedor saved = service.save(tarifa);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TarifaContenedor> update(@PathVariable UUID id, @RequestBody TarifaContenedor datos) {
        TarifaContenedor updated = service.update(id, datos);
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