package back.flota.msflota.Controllers;

import back.flota.msflota.DTOs.camion.CamionCreateDTO;
import back.flota.msflota.DTOs.camion.CamionDTO;
import back.flota.msflota.DTOs.camion.CamionDetalleDTO;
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
    public List<CamionDTO> findAll() {
        return camionService.findAll();
    }

    @GetMapping("/{id}")
    public CamionDetalleDTO findById(@PathVariable UUID id) {
        return camionService.findById(id);
    }

    @PostMapping
    public CamionDTO save(@RequestBody CamionCreateDTO camion) {
        return camionService.save(camion);
    }

    @PutMapping("/{id}")
    public CamionDTO update(@PathVariable UUID id, @RequestBody Camion camionDetails) {
        return camionService.update(id, camionDetails);
    }

    @PatchMapping("/{id}")
    public CamionDTO partialUpdate(@PathVariable UUID id, @RequestBody Camion camionDetails) {
        return camionService.update(id, camionDetails);
    }

    @PatchMapping("/{id}/estado")
    public CamionDTO updateEstado(@PathVariable UUID id, @RequestBody Long estadoId) {
        return camionService.updateEstado(id, estadoId);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable UUID id) {
        camionService.deleteById(id);
    }
}
