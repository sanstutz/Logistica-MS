package back.solicitudes.Controllers;

import back.solicitudes.Models.Solicitud;
import back.solicitudes.Services.SolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {
    @Autowired
    private SolicitudService solicitudService;

    @GetMapping
    public List<Solicitud> getSolicitudes(){
        return solicitudService.findAll();
    }

    @GetMapping("/{id}")
    public Solicitud getSolicitudById(@PathVariable UUID id){
        return solicitudService.findById(id);
    }

    @PostMapping
    public Solicitud create(@RequestBody Solicitud solicitud){
        return solicitudService.save(solicitud);
    }

    @PutMapping("/{id}")
    public Solicitud update(@PathVariable UUID id, @RequestBody Solicitud solicitudDetails) {
        return solicitudService.update(id, solicitudDetails);
    }

    @PatchMapping("/{id}")
    public Solicitud partialUpdate(@PathVariable UUID id, @RequestBody Solicitud solicitudDetails) {
        return solicitudService.partialUpdate(id, solicitudDetails);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        solicitudService.deleteById(id);
    }


}
