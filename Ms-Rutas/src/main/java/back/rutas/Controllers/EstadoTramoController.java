package back.rutas.Controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import back.rutas.Services.EstadoTramoService;

@RestController
@RequestMapping("/api/estados-tramo")
public class EstadoTramoController {

    private static final Logger log = LoggerFactory.getLogger(EstadoTramoController.class);

    @Autowired
    private EstadoTramoService estadoTramoService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        log.info("GET /api/estados-tramo - Obteniendo todos los estados de tramo");
        List<Map<String, Object>> estados = estadoTramoService.findAll();
        log.info("GET /api/estados-tramo - Se encontraron {} estados", estados.size());
        return ResponseEntity.ok(estados);
    }
}
