package back.solicitudes.Controllers;

import back.solicitudes.Services.EstadoContenedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estados-contenedor")
public class EstadoContenedorController {

    @Autowired
    private EstadoContenedorService estadoContenedorService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>> >getEstadosContenedor(){
        return ResponseEntity.ok(estadoContenedorService.findAll());
    }

}
