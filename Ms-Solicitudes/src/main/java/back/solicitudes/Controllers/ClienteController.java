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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private static final Logger log = LoggerFactory.getLogger(ClienteController.class);

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> findAll() {
        log.info("GET /api/clientes - Obteniendo todos los clientes");
        List<ClienteDTO> clientes = clienteService.findAll();
        log.debug("Retornando {} clientes", clientes.size());
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDetalleDTO> findById(@PathVariable UUID id) {
        log.info("GET /api/clientes/{} - Obteniendo cliente por ID", id);
        ClienteDetalleDTO cliente = clienteService.findById(id);
        return ResponseEntity.ok(cliente);
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> save(
            @Valid @RequestBody ClienteCreacionDTO clienteDTO) {
        log.info("POST /api/clientes - Creando nuevo cliente");
        ClienteDTO cliente = clienteService.createCliente(clienteDTO);
        log.info("Cliente creado con ID: {}", cliente.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(cliente);
    }

    @GetMapping("/{id}/contenedores")
    public ResponseEntity<List<ContenedorDTO>> getContenedoresByClienteId(@PathVariable UUID id) {
        log.info("GET /api/clientes/{}/contenedores - Obteniendo contenedores del cliente", id);
        List<ContenedorDTO> contenedores = clienteService.getContenedoresByClienteIdDTO(id);
        return ResponseEntity.ok(contenedores);
    }

    @GetMapping("/{id}/solicitudes")
    public ResponseEntity<List<SolicitudResumenDTO>> getSolicitudesByClienteId(@PathVariable UUID id) {
        log.info("GET /api/clientes/{}/solicitudes - Obteniendo solicitudes del cliente", id);
        List<SolicitudResumenDTO> solicitudes = clienteService.getSolicitudesByClienteIdDTO(id);
        return ResponseEntity.ok(solicitudes);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> update(@PathVariable UUID id,
                                             @Valid @RequestBody ClienteCreacionDTO dto) {
        log.info("PUT /api/clientes/{} - Actualizando cliente", id);
        ClienteDTO cliente = clienteService.updateCliente(id, dto);
        return ResponseEntity.ok(cliente);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteDTO> partialUpdate(@PathVariable UUID id,
                                                    @Valid @RequestBody ClienteActualizacionDTO dto) {
        log.info("PATCH /api/clientes/{} - Actualizando parcialmente cliente", id);
        ClienteDTO cliente = clienteService.partialUpdateCliente(id, dto);
        return ResponseEntity.ok(cliente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteById(@PathVariable UUID id) {
        log.info("DELETE /api/clientes/{} - Eliminando cliente", id);
        clienteService.deleteById(id);
        log.info("Cliente eliminado exitosamente");
        return ResponseEntity.noContent().build();
    }
}