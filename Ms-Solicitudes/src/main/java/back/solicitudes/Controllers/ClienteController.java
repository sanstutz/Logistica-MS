package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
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
        List<ClienteDTO> clienteDTOS = clienteService.findAllDTO();
        return ResponseEntity.ok(clienteDTOS);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDetalleDTO> findById(@PathVariable UUID id) {
        ClienteDetalleDTO clienteDetalleDTO = clienteService.findByIdDTO(id);
        if (clienteDetalleDTO == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(clienteDetalleDTO);
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> save(@Valid @RequestBody ClienteCreacionDTO clienteDTO) {
        ClienteDTO responseDTO = clienteService.createCliente(clienteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/{id}/contenedores")
    public ResponseEntity<List<ContenedorResumenDTO>> getContenedoresByClienteId(@PathVariable UUID id) {
        List<ContenedorResumenDTO> dtos = clienteService.getContenedoresByClienteIdDTO(id);
        if (dtos == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/solicitudes")
    public ResponseEntity<List<SolicitudResumenDTO>> getSolicitudesByClienteId(@PathVariable UUID id) {
        List<SolicitudResumenDTO> dtos = clienteService.getSolicitudesByClienteIdDTO(id);
        if (dtos == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> update(@PathVariable UUID id, @Valid @RequestBody ClienteActualizacionDTO dto) {
        ClienteDTO clienteActualizado = clienteService.updateCliente(id, dto);
        if (clienteActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(clienteActualizado);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteDTO> partialUpdate(@PathVariable UUID id, @RequestBody ClienteActualizacionDTO dto) {
        ClienteDTO clienteActualizado = clienteService.partialUpdateCliente(id, dto);
        if (clienteActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(clienteActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        clienteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/mi-perfil")
    public String getMiPerfil() {
        // Lógica para obtener el cliente autenticado
        // Por simplicidad, aquí devolvemos un cliente de ejemplo
        return "Cliente autenticado";
    }
}