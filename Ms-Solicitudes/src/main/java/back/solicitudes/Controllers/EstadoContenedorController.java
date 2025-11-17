package back.solicitudes.Controllers;

import back.solicitudes.Services.EstadoContenedorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estados-contenedor")
public class EstadoContenedorController {

    private static final Logger log = LoggerFactory.getLogger(EstadoContenedorController.class);

    @Autowired
    private EstadoContenedorService estadoContenedorService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>> >getEstadosContenedor(){
        log.info("GET /api/estados-contenedor - Obteniendo todos los estados de contenedor");
        List<Map<String, Object>> estados = estadoContenedorService.findAll();
        log.debug("Retornando {} estados de contenedor", estados.size());
        return ResponseEntity.ok(estados);
    }

}
