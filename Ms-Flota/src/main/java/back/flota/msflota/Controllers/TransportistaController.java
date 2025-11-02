package back.flota.msflota.Controllers;

import back.flota.msflota.models.Transportista;
import back.flota.msflota.services.TransportistaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/trasnportistas")
public class TransportistaController {

    @Autowired
    private TransportistaService transportistaService;

    @GetMapping
    public List<Transportista> findAll() {
        return transportistaService.findAll();
    }

    @GetMapping("/{id}")
    public Transportista findById(@PathVariable UUID id) {
        return transportistaService.findById(id);
    }

    @GetMapping("/{id}/camiones")
    public List<?> getCamionesByTransportistaId(@PathVariable UUID id) {
        return transportistaService.getCamionesByTransportistaId(id);
    }

    @GetMapping("/{id}/tramos")
    public List<Map<String, Object>> getTramosByTransportistaId(@PathVariable UUID id) {
        return transportistaService.getTramosByTransportista(id);
    }

    @PostMapping
    public Transportista create(@RequestBody Transportista transportista) {
        return transportistaService.save(transportista);
    }

    @PutMapping("/{id}")
    public Transportista update(@PathVariable UUID id, @RequestBody Transportista transportistaDetails) {
        return transportistaService.update(id, transportistaDetails);
    }

    @PatchMapping("/{id}")
    public Transportista partialUpdate(@PathVariable UUID id, @RequestBody Transportista transportistaDetails) {
        return transportistaService.update(id, transportistaDetails);
    }

    @PatchMapping("/{id}/tramos/{idTramo}/inicio")
    public void updateTramoInicio(@PathVariable UUID id, @PathVariable UUID idTramo) {
        transportistaService.updateTramoInicio(id, idTramo);
    }

    @PatchMapping("/{id}/tramos/{idTramo}/fin")
    public void updateTramoFin(@PathVariable UUID id, @PathVariable UUID idTramo) {
        transportistaService.updateTramoFin(id, idTramo);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable UUID id) {
        transportistaService.deleteById(id);
    }

}
