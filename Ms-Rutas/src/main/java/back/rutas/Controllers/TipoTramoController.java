package back.rutas.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.Models.TipoTramo;
import back.rutas.Services.TipoTramoService;

@RestController
@RequestMapping("/api/tipos-tramo")
public class TipoTramoController {
    @Autowired
    private TipoTramoService tipoTramoService;

    @GetMapping
    public List<TipoTramo> findAll() {
        return tipoTramoService.findAll();
    }

    @GetMapping("/{id}")
    public TipoTramo findByID(@PathVariable int id) {
        return tipoTramoService.findById(id);
    }
}
