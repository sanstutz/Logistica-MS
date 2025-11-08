package back.solicitudes.Controllers;

import back.solicitudes.Models.Contenedor;
import back.solicitudes.Services.ContenedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contenedores")
public class ContenedorController {
    @Autowired
    private ContenedorService contenedorService;

    @GetMapping
    public List<Contenedor> findAll() {
        return contenedorService.findAll();
    }

    @GetMapping("/{id}")
    public Contenedor findById(@PathVariable UUID id) {
        return contenedorService.findById(id);
    }

    @PostMapping
    public Contenedor add(@RequestBody Contenedor contenedor) {
        return contenedorService.save(contenedor);
    }

    @PutMapping("/{id}")
    public Contenedor update(@PathVariable UUID id, @RequestBody Contenedor contenedorDetails) {
        return contenedorService.update(id, contenedorDetails);
    }

    @PatchMapping("/{id}")
    public Contenedor partialUpdate(@PathVariable UUID id, @RequestBody Contenedor contenedorDetails) {
        return contenedorService.partialUpdate(id, contenedorDetails);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        contenedorService.delete(id);
    }

    @PatchMapping("/{id}/estado")
    public Contenedor updateEstado(@PathVariable UUID id, @RequestBody String estadoUpdate) {
        return contenedorService.updateEstado(id, estadoUpdate);
    }

}
