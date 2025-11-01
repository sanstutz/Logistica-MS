package back.depositos.msdepositos.Controllers;

import back.depositos.msdepositos.Models.Deposito;
import back.depositos.msdepositos.Services.DepositoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/depositos")
// /api/depositos
public class DepositoController {

    @Autowired
    private DepositoService depositoService;

    @GetMapping
    public List<Deposito> obtenerTodos(@RequestParam(required = false) String nombre){

        return depositoService.obtenerTodos(nombre);
    }

    @GetMapping("/{id}")
    public Deposito obtenerPorId(@PathVariable Long id){
        return depositoService.findById(id);
    }

    @PostMapping
    public Deposito guardarDeposito(@RequestBody Deposito deposito){
        return depositoService.guardarDeposito(deposito);
    }

    @DeleteMapping("/{id}")
    public void borrarDeposito(@PathVariable Long id) {
        depositoService.borrarDeposito(id);
    }
}
