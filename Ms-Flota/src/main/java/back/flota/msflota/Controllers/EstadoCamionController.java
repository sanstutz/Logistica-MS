package back.flota.msflota.Controllers;


import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.services.EstadoCamionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estados-camion")
public class EstadoCamionController {
    @Autowired
    private EstadoCamionService estadoCamionService;

    @GetMapping
    public List<EstadoCamion> getEstadosCamion(){
        return estadoCamionService.findAll();
    }

    @GetMapping("/{id}")
    public EstadoCamion getEstadoCamionById(@PathVariable Long id){
        return estadoCamionService.findById(id);
    }

    @PostMapping
    public EstadoCamion createEstadoCamion(@RequestBody EstadoCamion estadoCamion){
        return estadoCamionService.save(estadoCamion);
    }

    @DeleteMapping("/{id}")
    public void deleteEstadoCamion(@PathVariable Long id) {
        estadoCamionService.delete(id);
    }
}
