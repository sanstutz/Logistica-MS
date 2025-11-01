package back.tarifas.mstarifas.Controllers;

import back.tarifas.mstarifas.Models.TarifaCamion;
import back.tarifas.mstarifas.Repositories.TarifaCamionRepository;
import back.tarifas.mstarifas.Services.TarifaCamionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tarifas-camion")
public class TarifaCamionController {
    @Autowired
    public TarifaCamionService tarifaCamionService;


    @GetMapping
    public List<TarifaCamion> findAll() {
        return tarifaCamionService.findAll();
    }

    @GetMapping("/{id}")
    public TarifaCamion findById(@PathVariable long id) {
        return tarifaCamionService.findById(id);
    }

    @PostMapping
    public TarifaCamion save(@RequestBody TarifaCamion tarifaCamion) {
        return tarifaCamionService.save(tarifaCamion);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable long id) {
        tarifaCamionService.deleteById(id);
    }
}
