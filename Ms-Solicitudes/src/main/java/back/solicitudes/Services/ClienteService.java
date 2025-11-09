package back.solicitudes.Services;

import back.solicitudes.DTOs.cliente.ClienteActualizacionDTO;
import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDetalleDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.Mappers.ClienteMapper;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Mappers.SolicitudMapper;
import back.solicitudes.Models.Cliente;
import back.solicitudes.Repositories.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    public List<ClienteDTO> findAll() {
        return ClienteMapper.INSTANCE.clienteToClienteDTO(clienteRepository.findAll());
    }

    public ClienteDetalleDTO findById(UUID id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));

        return ClienteMapper.INSTANCE.clienteToClienteDetalleDTO(cliente);
    }

    @Transactional
    public ClienteDTO createCliente(ClienteCreacionDTO dto) {
        validateEmail(dto.getEmail());
        validateKeycloak(dto.getKeycloakId());

        Cliente cliente = ClienteMapper.INSTANCE.clienteCreacionDTOToCliente(dto);
        Cliente saved = clienteRepository.save(cliente);
        return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
    }

    public ClienteDTO updateCliente(UUID id, ClienteCreacionDTO dto) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));

        validateEmail(dto.getEmail());
        validateKeycloak(dto.getKeycloakId());

        cliente.setKeycloakId(dto.getKeycloakId());
        cliente.setNombre(dto.getNombre());
        cliente.setApellido(dto.getApellido());
        cliente.setRazonSocial(dto.getRazonSocial());
        cliente.setTelefono(dto.getTelefono());
        cliente.setEmail(dto.getEmail());

        Cliente saved = clienteRepository.save(cliente);
        return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
    }

    public ClienteDTO partialUpdateCliente(UUID id, ClienteActualizacionDTO dto) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));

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
        return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
    }

    public void deleteById(UUID id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));
        clienteRepository.delete(cliente);
    }

    public List<ContenedorDTO> getContenedoresByClienteIdDTO(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + clienteId));
        return ContenedorMapper.INSTANCE.toContenedorDTO(cliente.getContenedores());
    }

    public List<SolicitudResumenDTO> getSolicitudesByClienteIdDTO(UUID id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));

        return SolicitudMapper.INSTANCE.solicitudToSolicitudResumenDTO(cliente.getSolicitudes());
    }

    public Cliente findClienteById(UUID id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));
    }

    private void validateEmail(String email) {

        boolean exists = clienteRepository.existsByEmail(email);

        if (exists) {
            throw new IllegalArgumentException("El email proporcionado ya está asociado a otro cliente.");
        }
    }

    private void validateKeycloak(UUID keycloakId) {

        boolean exists = clienteRepository.existsByKeycloakId(keycloakId);

        if (exists) {
            throw new IllegalArgumentException("El keycloakId proporcionado ya está asociado a otro cliente.");
        }
    }
}
