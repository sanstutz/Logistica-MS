package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.ContenedorDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDetalleDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.DTOs.cliente.ClienteActualizacionDTO;
import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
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
        return ResponseEntity.ok(clienteService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDetalleDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(clienteService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> save(
            @Valid @RequestBody ClienteCreacionDTO clienteDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.createCliente(clienteDTO));
    }

    @GetMapping("/{id}/contenedores")
    public ResponseEntity<List<ContenedorDTO>> getContenedoresByClienteId(@PathVariable UUID id) {
        return ResponseEntity.ok(clienteService.getContenedoresByClienteIdDTO(id));
    }

    @GetMapping("/{id}/solicitudes")
    public ResponseEntity<List<SolicitudResumenDTO>> getSolicitudesByClienteId(@PathVariable UUID id) {
        return ResponseEntity.ok(clienteService.getSolicitudesByClienteIdDTO(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> update(@PathVariable UUID id,
                                             @Valid @RequestBody ClienteCreacionDTO dto) {
        return ResponseEntity.ok(clienteService.updateCliente(id, dto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteDTO> partialUpdate(@PathVariable UUID id,
                                                    @Valid @RequestBody ClienteActualizacionDTO dto) {
        return ResponseEntity.ok(clienteService.partialUpdateCliente(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteById(@PathVariable UUID id) {
        clienteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}