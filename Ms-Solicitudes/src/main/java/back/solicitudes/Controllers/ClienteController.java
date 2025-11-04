package back.solicitudes.Controllers;

import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.Mappers.ClienteMapper;
import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.Solicitud;
import back.solicitudes.Services.ClienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> findAll() {
        List<Cliente> clientes = clienteService.findAll();
        List<ClienteDTO> clienteDTOS = ClienteMapper.clienteToClienteDTO(clientes);
        return ResponseEntity.ok(clienteDTOS);
    }

    @GetMapping("/mi-perfil")
    public String getMiPerfil() {
        // Lógica para obtener el cliente autenticado
        // Por simplicidad, aquí devolvemos un cliente de ejemplo
        return "Cliente autenticado";
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDetalleDTO> findById(@PathVariable UUID id) {
        Cliente cliente = clienteService.findById(id);
        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }
        ClienteDetalleDTO clienteDetalleDTO = ClienteMapper.clienteToClienteDetalleDTO(cliente);
        return ResponseEntity.ok(clienteDetalleDTO);
    }

    @GetMapping("/{id}/contenedores")
    public List<Contenedor> getContenedoresByClienteId(@PathVariable UUID id) {
        return clienteService.getContenedoresByClienteId(id);
    }

    @GetMapping("/{id}/solicitudes")
    public List<Solicitud> getSolicitudesByClienteId(@PathVariable UUID id) {
        return clienteService.getSolicitudesByClienteId(id);
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> save(
           @Valid @RequestBody ClienteCreacionDTO clienteDTO
    ) {
        Cliente cliente = ClienteMapper.clienteCreacionDTOToCliente(clienteDTO);
        Cliente saved = clienteService.save(cliente);
        ClienteDTO responseDTO = ClienteMapper.clienteToClienteDTO(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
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
