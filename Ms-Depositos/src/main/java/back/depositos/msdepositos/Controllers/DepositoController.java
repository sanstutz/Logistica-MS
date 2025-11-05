package back.depositos.msdepositos.Controllers;

import back.depositos.msdepositos.DTOs.request.DepositoRequestDTO;
import back.depositos.msdepositos.DTOs.response.DepositoResponseDTO;
import back.depositos.msdepositos.Services.DepositoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/depositos")
// /api/depositos
public class DepositoController {

    @Autowired
    private DepositoService depositoService;

    @GetMapping
    public ResponseEntity<List<DepositoResponseDTO>> obtenerTodos(@RequestParam(required = false) String nombre){
        List<DepositoResponseDTO> depositos = depositoService.obtenerTodos(nombre);
        return ResponseEntity.ok(depositos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepositoResponseDTO> obtenerPorId(@PathVariable Long id){
        DepositoResponseDTO deposito = depositoService.findById(id);
        if (deposito == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(deposito);
    }

    @PostMapping
    public ResponseEntity<DepositoResponseDTO> guardarDeposito(@Valid @RequestBody DepositoRequestDTO depositoRequestDTO){
        DepositoResponseDTO depositoGuardado = depositoService.guardarDeposito(depositoRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(depositoGuardado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrarDeposito(@PathVariable Long id) {
        depositoService.borrarDeposito(id);
        return ResponseEntity.noContent().build();
    }
}
