package back.rutas.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.Models.EstadoRuta;
import back.rutas.Services.EstadoRutaService;

@RestController
@RequestMapping("/api/estados-ruta")
public class EstadoRutaController {
    @Autowired
    private EstadoRutaService estadoRutaService;

    @GetMapping("/health-check")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Endpoint escuchando");
    }

    @GetMapping
    public List<EstadoRuta> findAll() {
        return estadoRutaService.findAll();
    }

    @GetMapping("/{id}")
    public EstadoRuta findById(@PathVariable int id) {
        return estadoRutaService.findById(id);
    }
}
