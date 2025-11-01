package back.flota.msflota.Controllers;

import back.flota.msflota.Models.Camion;
import back.flota.msflota.Repositories.CamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/camiones")
public class CamionController {
    @Autowired
    private CamionRepository camionRepository;

    @GetMapping
    public List<Camion> findAll() {
        return camionRepository.findAll();
    }

    @GetMapping("/{id}")
    public Camion findById(@PathVariable long id) {
        return camionRepository.findById(id).orElse(null);
    }

    @PostMapping
    public Camion save(@RequestBody Camion camion) {
        return camionRepository.save(camion);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable long id) {
        camionRepository.deleteById(id);
    }
}
