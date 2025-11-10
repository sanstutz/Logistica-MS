package back.flota.msflota.Controllers;


import back.flota.msflota.services.EstadoCamionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estados-camion")
public class EstadoCamionController {
    @Autowired
    private EstadoCamionService estadoCamionService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getEstadosCamion(){
        return ResponseEntity.ok(estadoCamionService.findAll());
    }

}
