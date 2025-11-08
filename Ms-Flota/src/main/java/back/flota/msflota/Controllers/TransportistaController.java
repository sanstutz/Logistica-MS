package back.flota.msflota.Controllers;

import back.flota.msflota.DTOs.camion.CamionSimpleDTO;
import back.flota.msflota.DTOs.transportista.TransportistaCreateDTO;
import back.flota.msflota.DTOs.transportista.TransportistaDTO;
import back.flota.msflota.DTOs.transportista.TransportistaDetalleDTO;
import back.flota.msflota.models.Transportista;
import back.flota.msflota.services.TransportistaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/transportistas")
public class TransportistaController {

    @Autowired
    private TransportistaService transportistaService;

    @GetMapping
    public List<TransportistaDTO> findAll() {
        return transportistaService.findAll();
    }

    @GetMapping("/{id}")
    public TransportistaDetalleDTO findById(@PathVariable UUID id) {
        return transportistaService.findById(id);
    }

    @GetMapping("/{id}/camiones")
    public List<CamionSimpleDTO> getCamionesByTransportistaId(@PathVariable UUID id) {
        return transportistaService.getCamionesByTransportistaId(id);
    }

    @GetMapping("/{id}/tramos")
    public List<Map<String, Object>> getTramosByTransportistaId(@PathVariable UUID id) {
        return transportistaService.getTramosByTransportista(id);
    }

    @PostMapping
    public TransportistaDTO create(@RequestBody TransportistaCreateDTO transportista) {
        return transportistaService.save(transportista);
    }

    @PutMapping("/{id}")
    public TransportistaDTO update(@PathVariable UUID id, @RequestBody Transportista transportistaDetails) {
        return transportistaService.update(id, transportistaDetails);
    }

    @PatchMapping("/{id}")
    public TransportistaDTO partialUpdate(@PathVariable UUID id, @RequestBody Transportista transportistaDetails) {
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
