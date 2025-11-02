package back.solicitudes.Controllers;

import back.solicitudes.Models.Cliente;
import back.solicitudes.Services.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public List<Cliente> findAll() {
        return clienteService.findAll();
    }

    @GetMapping("/{id}")
    public Cliente findById(@PathVariable UUID id) {
        return clienteService.findById(id);
    }

    @PostMapping
    public Cliente save(@RequestBody Cliente cliente) {
        return clienteService.save(cliente);
    }

    @PutMapping("/{id}")
    public Cliente update(@PathVariable UUID id, @RequestBody Cliente clienteDetails) {
        return clienteService.update(id, clienteDetails);
    }

    @PatchMapping("/{id}")
    public Cliente partialUpdate(@PathVariable UUID id, @RequestBody Cliente clienteDetails) {
        return clienteService.partialUpdate(id, clienteDetails);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable UUID id) {
        clienteService.deleteById(id);
    }

}
