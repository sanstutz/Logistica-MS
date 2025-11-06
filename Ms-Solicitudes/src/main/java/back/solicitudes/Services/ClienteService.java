package back.solicitudes.Services;

import back.solicitudes.DTOs.cliente.ClienteActualizacionDTO;
import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.Mappers.ClienteMapper;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Mappers.SolicitudMapper;
import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.Solicitud;
import back.solicitudes.Repositories.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {
    @Autowired
    private ClienteRepository clienteRepository;

    // Métodos que retornan DTOs
    public List<ClienteDTO> findAllDTO() {
        List<Cliente> clientes = clienteRepository.findAll();
        return ClienteMapper.INSTANCE.clienteToClienteDTO(clientes);
    }

    public ClienteDetalleDTO findByIdDTO(UUID id) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente == null) {
            return null;
        }
        return ClienteMapper.INSTANCE.clienteToClienteDetalleDTO(cliente);
    }

    public ClienteDTO createCliente(ClienteCreacionDTO dto) {
        Cliente cliente = ClienteMapper.INSTANCE.clienteCreacionDTOToCliente(dto);
        Cliente saved = clienteRepository.save(cliente);
        return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
    }

    public ClienteDTO updateCliente(UUID id, ClienteActualizacionDTO dto) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            cliente.setNombre(dto.getNombre());
            cliente.setApellido(dto.getApellido());
            cliente.setRazonSocial(dto.getRazonSocial());
            cliente.setTelefono(dto.getTelefono());
            Cliente saved = clienteRepository.save(cliente);
            return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
        }
        return null;
    }

    public ClienteDTO partialUpdateCliente(UUID id, ClienteActualizacionDTO dto) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            if (dto.getNombre() != null) {
                cliente.setNombre(dto.getNombre());
            }
            if (dto.getApellido() != null) {
                cliente.setApellido(dto.getApellido());
            }
            if (dto.getRazonSocial() != null) {
                cliente.setRazonSocial(dto.getRazonSocial());
            }
            if (dto.getTelefono() != null) {
                cliente.setTelefono(dto.getTelefono());
            }
            Cliente saved = clienteRepository.save(cliente);
            return ClienteMapper.INSTANCE.clienteToClienteDTO(saved);
        }
        return null;
    }

    public List<ContenedorResumenDTO> getContenedoresByClienteIdDTO(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId).orElse(null);
        if (cliente != null) {
            List<Contenedor> contenedores = cliente.getContenedores();
            return ContenedorMapper.INSTANCE.contenedorToResumenDTO(contenedores);
        }
        return null;
    }

    public List<SolicitudResumenDTO> getSolicitudesByClienteIdDTO(UUID id) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            List<Solicitud> solicitudes = cliente.getSolicitudes();
            return SolicitudMapper.INSTANCE.solicitudToSolicitudResumenDTO(solicitudes);
        }
        return null;
    }

    // Métodos legacy que retornan entidades (mantener si son usados en otros lugares)
    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    public Cliente findById(UUID id) {
        return clienteRepository.findById(id).orElse(null);
    }

    public List<Contenedor> getContenedoresByClienteId(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId).orElse(null);
        if (cliente != null) {
            return cliente.getContenedores();
        }
        return null;
    }

    public Cliente save(Cliente cliente) {
        // Este save es para CREAR (viene de ClienteCreacionDTO)
        return clienteRepository.save(cliente);
    }

    public Cliente update(UUID id, ClienteActualizacionDTO dto) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            // Mapeamos los campos del DTO a la entidad
            cliente.setNombre(dto.getNombre());
            cliente.setApellido(dto.getApellido());
            cliente.setRazonSocial(dto.getRazonSocial());
            cliente.setTelefono(dto.getTelefono());
            return clienteRepository.save(cliente);
        }
        return null; // El controller manejará el 404
    }

    public Cliente partialUpdate(UUID id, ClienteActualizacionDTO dto) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            // Mapeo parcial (solo si el campo no es nulo en el DTO)
            if (dto.getNombre() != null) {
                cliente.setNombre(dto.getNombre());
            }
            if (dto.getApellido() != null) {
                cliente.setApellido(dto.getApellido());
            }
            if (dto.getRazonSocial() != null) {
                cliente.setRazonSocial(dto.getRazonSocial());
            }
            if (dto.getTelefono() != null) {
                cliente.setTelefono(dto.getTelefono());
            }
            return clienteRepository.save(cliente);
        }
        return null; // El controller manejará el 404
    }

    public void deleteById(UUID id) {
        clienteRepository.deleteById(id);
    }

    public List<Solicitud> getSolicitudesByClienteId(UUID id) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            return cliente.getSolicitudes();
        }
        return null;
    }
}