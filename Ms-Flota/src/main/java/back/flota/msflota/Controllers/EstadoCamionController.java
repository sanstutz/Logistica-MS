package back.flota.msflota.Controllers;


import back.flota.msflota.services.EstadoCamionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estados-camion")
public class EstadoCamionController {
    private static final Logger logger = LoggerFactory.getLogger(EstadoCamionController.class);

    @Autowired
    private EstadoCamionService estadoCamionService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getEstadosCamion(){
        logger.info("GET /api/estados-camion - Solicitud para obtener todos los estados de camion");
        ResponseEntity<List<Map<String, Object>>> response = ResponseEntity.ok(estadoCamionService.findAll());
        logger.info("GET /api/estados-camion - Respuesta exitosa con {} estados", response.getBody().size());
        return response;
    }

}
