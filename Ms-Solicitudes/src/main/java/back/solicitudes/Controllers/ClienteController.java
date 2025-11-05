package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.DTOs.cliente.ClienteActualizacionDTO;
import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.Mappers.ClienteMapper;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Mappers.SolicitudMapper;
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

    @Autowired
    private ClienteMapper clienteMapper;

    @Autowired
    private ContenedorMapper contenedorMapper;

    @Autowired
    private SolicitudMapper solicitudMapper;

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> findAll() {
        List<Cliente> clientes = clienteService.findAll();
        List<ClienteDTO> clienteDTOS = clienteMapper.clienteToClienteDTO(clientes);
        return ResponseEntity.ok(clienteDTOS);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDetalleDTO> findById(@PathVariable UUID id) {
        Cliente cliente = clienteService.findById(id);
        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }
        ClienteDetalleDTO clienteDetalleDTO = clienteMapper.clienteToClienteDetalleDTO(cliente);
        return ResponseEntity.ok(clienteDetalleDTO);
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> save(
            @Valid @RequestBody ClienteCreacionDTO clienteDTO
    ) {
        Cliente cliente = clienteMapper.clienteCreacionDTOToCliente(clienteDTO);
        Cliente saved = clienteService.save(cliente);
        ClienteDTO responseDTO = clienteMapper.clienteToClienteDTO(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/{id}/contenedores")
    public ResponseEntity<List<ContenedorResumenDTO>> getContenedoresByClienteId(@PathVariable UUID id) {
        // 1. El servicio nos da las entidades (Modelos)
        List<Contenedor> contenedores = clienteService.getContenedoresByClienteId(id);
        if (contenedores == null) {
            return ResponseEntity.notFound().build();
        }
        // 2. El controller traduce de Entidad -> DTO
        List<ContenedorResumenDTO> dtos = contenedorMapper.contenedorToResumenDTO(contenedores);
        // 3. Devolvemos el DTO
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/solicitudes")
    public ResponseEntity<List<SolicitudResumenDTO>> getSolicitudesByClienteId(@PathVariable UUID id) {
        // 1. El servicio nos da las entidades
        List<Solicitud> solicitudes = clienteService.getSolicitudesByClienteId(id);
        if (solicitudes == null) {
            return ResponseEntity.notFound().build();
        }
        // 2. El controller traduce de Entidad -> DTO
        List<SolicitudResumenDTO> dtos = solicitudMapper.solicitudToSolicitudResumenDTO(solicitudes);
        // 3. Devolvemos el DTO
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> update(@PathVariable UUID id, @Valid @RequestBody ClienteActualizacionDTO dto) {
        Cliente clienteActualizado = clienteService.update(id, dto);
        if (clienteActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        // Devolvemos un DTO resumen
        return ResponseEntity.ok(clienteMapper.clienteToClienteDTO(clienteActualizado));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteDTO> partialUpdate(@PathVariable UUID id, @RequestBody ClienteActualizacionDTO dto) {
        Cliente clienteActualizado = clienteService.partialUpdate(id, dto);
        if (clienteActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        // Devolvemos un DTO resumen
        return ResponseEntity.ok(clienteMapper.clienteToClienteDTO(clienteActualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        clienteService.deleteById(id);
        return ResponseEntity.noContent().build(); // Es buena práctica devolver 204 No Content
    }


    @GetMapping("/mi-perfil")
    public String getMiPerfil() {
        // Lógica para obtener el cliente autenticado
        // Por simplicidad, aquí devolvemos un cliente de ejemplo
        return "Cliente autenticado";
    }
}