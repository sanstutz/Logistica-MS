package back.solicitudes.Controllers;

import back.solicitudes.Models.EstadoContenedor;
import back.solicitudes.Services.EstadoContenedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/estados-contenedor")
public class EstadoContenedorController {
    @Autowired
    public EstadoContenedorService estadoContenedorService;

    @GetMapping
    public List<EstadoContenedor> getEstadosContenedor(){
        return estadoContenedorService.findAll();
    }

    @GetMapping("/{id}")
    public EstadoContenedor getEstadoContenedorById(@PathVariable Long id){
        return estadoContenedorService.findById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteEstadoContenedor(@PathVariable Long id) {
        estadoContenedorService.deleteById(id);
    }
}
