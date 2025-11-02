package back.flota.msflota.Controllers;

import back.flota.msflota.models.Camion;
import back.flota.msflota.services.CamionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/camiones")
public class CamionController {
    @Autowired
    private CamionService camionService;

    @GetMapping
    public List<Camion> findAll() {
        return camionService.findAll();
    }

    @GetMapping("/{id}")
    public Camion findById(@PathVariable UUID id) {
        return camionService.findById(id);
    }

    @PostMapping
    public Camion save(@RequestBody Camion camion) {
        return camionService.save(camion);
    }

    @PutMapping("/{id}")
    public Camion update(@PathVariable UUID id, @RequestBody Camion camionDetails) {
        return camionService.update(id, camionDetails);
    }

    @PatchMapping("/{id}")
    public Camion partialUpdate(@PathVariable UUID id, @RequestBody Camion camionDetails) {
        return camionService.update(id, camionDetails);
    }

    @PatchMapping("/{id}/estado")
    public Camion updateEstado(@PathVariable UUID id, @RequestBody Long estadoId) {
        return camionService.updateEstado(id, estadoId);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable UUID id) {
        camionService.deleteById(id);
    }
}
