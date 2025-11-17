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

import back.rutas.Services.TipoTramoService;

@RestController
@RequestMapping("/api/tipos-tramo")
public class TipoTramoController {

    private static final Logger log = LoggerFactory.getLogger(TipoTramoController.class);

    @Autowired
    private TipoTramoService tipoTramoService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        log.info("GET /api/tipos-tramo - Obteniendo todos los tipos de tramo");
        List<Map<String, Object>> tipos = tipoTramoService.findAll();
        log.info("GET /api/tipos-tramo - Se encontraron {} tipos", tipos.size());
        return ResponseEntity.ok(tipos);
    }
}
