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

import back.rutas.Services.EstadoRutaService;

@RestController
@RequestMapping("/api/estados-ruta")
public class EstadoRutaController {

    private static final Logger log = LoggerFactory.getLogger(EstadoRutaController.class);

    @Autowired
    private EstadoRutaService estadoRutaService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        log.info("GET /api/estados-ruta - Obteniendo todos los estados de ruta");
        List<Map<String, Object>> estados = estadoRutaService.findAll();
        log.info("GET /api/estados-ruta - Se encontraron {} estados", estados.size());
        return ResponseEntity.ok(estados);
    }

}
