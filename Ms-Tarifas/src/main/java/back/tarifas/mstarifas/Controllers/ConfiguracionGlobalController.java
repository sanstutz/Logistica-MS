package back.tarifas.mstarifas.Controllers;

import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import back.tarifas.mstarifas.services.ConfiguracionGlobalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/configuracion-global")
@RequiredArgsConstructor
public class ConfiguracionGlobalController {

    private final ConfiguracionGlobalService service;

    @GetMapping("/")
    public ResponseEntity<List<ConfiguracionGlobal>> findAll() {
        List<ConfiguracionGlobal> configuracionGlobals = service.findAll();
        return ResponseEntity.ok().body(configuracionGlobals);
    }

    @GetMapping("/{clave}")
    public ResponseEntity<ConfiguracionGlobal> findByClave(@PathVariable String clave) {
        ConfiguracionGlobal config = service.findByClave(clave);
        if (config != null) {
            return ResponseEntity.ok(config);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/")
    public ResponseEntity<ConfiguracionGlobal> create(@RequestBody ConfiguracionGlobal config) {
        ConfiguracionGlobal savedConfig = service.save(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedConfig);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConfiguracionGlobal> update(@PathVariable UUID id, @RequestBody ConfiguracionGlobal datos) {
        ConfiguracionGlobal updatedConfig = service.update(id, datos);
        if (updatedConfig != null) {
            return ResponseEntity.ok(updatedConfig);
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