package back.rutas.Controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.Services.EstadoRutaService;

@RestController
@RequestMapping("/api/estados-ruta")
public class EstadoRutaController {
    @Autowired
    private EstadoRutaService estadoRutaService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(estadoRutaService.findAll());
    }

}
