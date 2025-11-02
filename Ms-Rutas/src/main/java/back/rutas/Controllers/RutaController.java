package back.rutas.Controllers;


import back.rutas.Models.Ruta;
import back.rutas.Services.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {

    @Autowired
    private RutaService rutaService;

    @GetMapping("/health-check")
    public ResponseEntity<String> healthChech() {
        return ResponseEntity.ok("Endpoint escuchando");
    }

    @GetMapping
    public List<Ruta> findAll(){
        return rutaService.findAll();
    }

    @GetMapping("/{id}")
    public Ruta findById(@PathVariable String id){
        UUID uuid = UUID.fromString(id);
        return rutaService.findById(uuid);
    }

    @PostMapping
    public Ruta save(@RequestBody Ruta ruta){
        return rutaService.save(ruta);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable String id) {
        UUID uuid = UUID.fromString(id);
        rutaService.deleteById(uuid);
    }
}
