package back.solicitudes.Controllers;

import back.solicitudes.Services.EstadoSolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estados-solicitud")
public class EstadoSolicitudController {

    @Autowired
    private EstadoSolicitudService estadoSolicitudService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(estadoSolicitudService.findAll());
    }
}