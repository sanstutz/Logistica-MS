package back.rutas.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.Models.EstadoTramo;
import back.rutas.Services.EstadoTramoService;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/estados-tramo")
public class EstadoTramoController {
    @Autowired
    private EstadoTramoService estadoTramoService;

    @GetMapping
    public List<EstadoTramo> findAll() {
        return estadoTramoService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable int id) {
        try {
            return ResponseEntity.ok(estadoTramoService.findById(id));
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
