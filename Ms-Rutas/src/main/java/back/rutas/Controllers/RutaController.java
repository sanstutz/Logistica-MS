package back.rutas.Controllers;


import back.rutas.Models.Ruta;
import back.rutas.Services.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {

    @Autowired
    private RutaService rutaService;

    @GetMapping
    public List<Ruta> findAll(){
        return rutaService.findAll();
    }

    @GetMapping("/{id}")
    public Ruta findById(@PathVariable long id){
        return rutaService.findById(id);
    }

    @PostMapping
    public Ruta save(@RequestBody Ruta ruta){
        return rutaService.save(ruta);
    }
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable long id) {
        rutaService.deleteById(id);
    }
}
