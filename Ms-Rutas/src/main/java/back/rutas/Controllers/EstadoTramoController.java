package back.rutas.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.Models.EstadoTramo;
import back.rutas.Services.EstadoTramoService;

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
    public EstadoTramo findById(@PathVariable int id) {
        return estadoTramoService.findById(id);
    }
}
