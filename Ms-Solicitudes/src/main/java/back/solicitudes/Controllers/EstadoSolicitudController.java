package back.solicitudes.Controllers;

import back.solicitudes.Services.EstadoSolicitudService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estados-solicitud")
public class EstadoSolicitudController {

    private static final Logger log = LoggerFactory.getLogger(EstadoSolicitudController.class);

    @Autowired
    private EstadoSolicitudService estadoSolicitudService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        log.info("GET /api/estados-solicitud - Obteniendo todos los estados de solicitud");
        List<Map<String, Object>> estados = estadoSolicitudService.findAll();
        log.debug("Retornando {} estados de solicitud", estados.size());
        return ResponseEntity.ok(estados);
    }
}