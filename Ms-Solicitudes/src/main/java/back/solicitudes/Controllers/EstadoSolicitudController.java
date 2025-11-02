package back.solicitudes.Controllers;

import back.solicitudes.Models.EstadoSolicitud;
import back.solicitudes.Services.EstadoSolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estados-solicitud")
public class EstadoSolicitudController {
    @Autowired
    private EstadoSolicitudService estadoSolicitudService;

    @GetMapping
    public List<EstadoSolicitud> findAll() {
        return estadoSolicitudService.findAll();
    }

    @GetMapping("/{id}")
    public EstadoSolicitud findById(@PathVariable Long id) {
        return estadoSolicitudService.findById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        estadoSolicitudService.deleteById(id);
    }
}
