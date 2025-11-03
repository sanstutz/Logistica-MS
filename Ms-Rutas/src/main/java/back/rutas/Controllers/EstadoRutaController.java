package back.rutas.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.Models.EstadoRuta;
import back.rutas.Services.EstadoRutaService;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/estados-ruta")
public class EstadoRutaController {
    @Autowired
    private EstadoRutaService estadoRutaService;

    @GetMapping
    public List<EstadoRuta> findAll() {
        return estadoRutaService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable int id) {
        try {

            return ResponseEntity.ok(estadoRutaService.findById(id));
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
