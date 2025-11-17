package back.solicitudes.Services;

import back.solicitudes.DTOs.cliente.ClienteActualizacionDTO;
import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.Mappers.ClienteMapper;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Mappers.SolicitudMapper;
import back.solicitudes.Models.Cliente;
import back.solicitudes.Repositories.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {

    private static final Logger log = LoggerFactory.getLogger(ClienteService.class);

    @Autowired
    private ClienteRepository clienteRepository;

    public List<ClienteDTO> findAll() {
        log.info("Obteniendo lista de todos los clientes");
        List<ClienteDTO> clientes = ClienteMapper.INSTANCE.clienteToClienteDTO(clienteRepository.findAll());
        log.debug("Se encontraron {} clientes", clientes.size());
        return clientes;
    }

    public ClienteDetalleDTO findById(UUID id) {
        log.info("Buscando cliente con ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Cliente no encontrado con ID: " + id);
                });
        log.debug("Cliente encontrado: {}", cliente.getNombre());
        return ClienteMapper.INSTANCE.clienteToClienteDetalleDTO(cliente);
    }

    @Transactional
    public ClienteDTO createCliente(ClienteCreacionDTO dto) {
        log.info("Creando nuevo cliente con email: {}", dto.getEmail());
        validateEmail(dto.getEmail());
        validateKeycloak(dto.getKeycloakId());

        Cliente cliente = ClienteMapper.INSTANCE.clienteCreacionDTOToCliente(dto);
        Cliente saved = clienteRepository.save(cliente);
        log.info("Cliente creado exitosamente con ID: {}", saved.getId());
        return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
    }

    public ClienteDTO updateCliente(UUID id, ClienteCreacionDTO dto) {
        log.info("Actualizando cliente con ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Cliente no encontrado con ID: " + id);
                });

        validateEmail(dto.getEmail());
        validateKeycloak(dto.getKeycloakId());

        cliente.setKeycloakId(dto.getKeycloakId());
        cliente.setNombre(dto.getNombre());
        cliente.setApellido(dto.getApellido());
        cliente.setRazonSocial(dto.getRazonSocial());
        cliente.setTelefono(dto.getTelefono());
        cliente.setEmail(dto.getEmail());

        Cliente saved = clienteRepository.save(cliente);
        log.info("Cliente actualizado exitosamente con ID: {}", saved.getId());
        return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
    }

    public ClienteDTO partialUpdateCliente(UUID id, ClienteActualizacionDTO dto) {
        log.info("Actualizando parcialmente cliente con ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Cliente no encontrado con ID: " + id);
                });

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            cliente.setNombre(dto.getNombre().trim());
        }

        if (dto.getApellido() != null && !dto.getApellido().trim().isEmpty()) {
            cliente.setApellido(dto.getApellido().trim());
        }

        if (dto.getRazonSocial() != null && !dto.getRazonSocial().trim().isEmpty()) {
            cliente.setRazonSocial(dto.getRazonSocial().trim());
        }

        if (dto.getTelefono() != null && !dto.getTelefono().trim().isEmpty()) {
            cliente.setTelefono(dto.getTelefono().trim());
        }

        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            validateEmail(dto.getEmail());
            cliente.setEmail(dto.getEmail().trim());
        }

        Cliente saved = clienteRepository.save(cliente);
        log.info("Cliente actualizado parcialmente con ID: {}", saved.getId());
        return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
    }

    public void deleteById(UUID id) {
        log.info("Eliminando cliente con ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Cliente no encontrado con ID: " + id);
                });
        clienteRepository.delete(cliente);
        log.info("Cliente eliminado exitosamente con ID: {}", id);
    }

    public List<ContenedorDTO> getContenedoresByClienteIdDTO(UUID clienteId) {
        log.info("Obteniendo contenedores del cliente con ID: {}", clienteId);
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", clienteId);
                    return new EntityNotFoundException("Cliente no encontrado con ID: " + clienteId);
                });
        List<ContenedorDTO> contenedores = ContenedorMapper.INSTANCE.toContenedorDTO(cliente.getContenedores());
        log.debug("Se encontraron {} contenedores para el cliente {}", contenedores.size(), clienteId);
        return contenedores;
    }

    public List<SolicitudResumenDTO> getSolicitudesByClienteIdDTO(UUID id) {
        log.info("Obteniendo solicitudes del cliente con ID: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Cliente no encontrado con ID: " + id);
                });
        List<SolicitudResumenDTO> solicitudes = SolicitudMapper.INSTANCE.solicitudToSolicitudResumenDTO(cliente.getSolicitudes());
        log.debug("Se encontraron {} solicitudes para el cliente {}", solicitudes.size(), id);
        return solicitudes;
    }

    public Cliente findClienteById(UUID id) {
        log.debug("Buscando entidad Cliente con ID: {}", id);
        return clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Cliente no encontrado con ID: " + id);
                });
    }

    private void validateEmail(String email) {
        log.debug("Validando email: {}", email);
        boolean exists = clienteRepository.existsByEmail(email);

        if (exists) {
            log.warn("Intento de usar email duplicado: {}", email);
            throw new IllegalArgumentException("El email proporcionado ya está asociado a otro cliente.");
        }
    }

    private void validateKeycloak(UUID keycloakId) {
        log.debug("Validando keycloakId: {}", keycloakId);
        boolean exists = clienteRepository.existsByKeycloakId(keycloakId);

        if (exists) {
            log.warn("Intento de usar keycloakId duplicado: {}", keycloakId);
            throw new IllegalArgumentException("El keycloakId proporcionado ya está asociado a otro cliente.");
        }
    }
}
