package back.solicitudes.Mappers;

import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.Models.Cliente;

import java.util.List;

public class ClienteMapper {

    public static Cliente clienteCreacionDTOToCliente(ClienteCreacionDTO clienteDTO) {
        if (clienteDTO == null) {
            return null;
        }
        Cliente cliente = new Cliente();
        cliente.setKeycloakId(clienteDTO.getKeycloakId());
        cliente.setNombre(clienteDTO.getNombre());
        cliente.setApellido(clienteDTO.getApellido());
        cliente.setRazonSocial(clienteDTO.getRazonSocial());
        cliente.setTelefono(clienteDTO.getTelefono());
        cliente.setEmail(clienteDTO.getEmail());
        return cliente;
    }

    public static ClienteDTO clienteToClienteDTO(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        ClienteDTO clienteDTO = new ClienteDTO();
        clienteDTO.setId(cliente.getId());
        clienteDTO.setKeycloakId(cliente.getKeycloakId());
        clienteDTO.setNombre(cliente.getNombre());
        clienteDTO.setApellido(cliente.getApellido());
        clienteDTO.setRazonSocial(cliente.getRazonSocial());
        clienteDTO.setTelefono(cliente.getTelefono());
        clienteDTO.setEmail(cliente.getEmail());
        return clienteDTO;
    }

    public static List<ClienteDTO> clienteToClienteDTO(List<Cliente> clientes) {
        if (clientes == null) {
            return null;
        }
        return clientes.stream()
                .map(ClienteMapper::clienteToClienteDTO)
                .toList();
    }

    public static ClienteDetalleDTO clienteToClienteDetalleDTO(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        ClienteDetalleDTO clienteDetalleDTO = new ClienteDetalleDTO();
        clienteDetalleDTO.setId(cliente.getId());
        clienteDetalleDTO.setKeycloakId(cliente.getKeycloakId());
        clienteDetalleDTO.setNombre(cliente.getNombre());
        clienteDetalleDTO.setApellido(cliente.getApellido());
        clienteDetalleDTO.setRazonSocial(cliente.getRazonSocial());
        clienteDetalleDTO.setTelefono(cliente.getTelefono());
        clienteDetalleDTO.setEmail(cliente.getEmail());
        clienteDetalleDTO.setContenedores(
                ContenedorMapper.contenedorToResumenDTO(cliente.getContenedores())
        );
        clienteDetalleDTO.setSolicitudes(
                SolicitudMapper.solicitudToSolicitudResumenDTO(cliente.getSolicitudes())
        );
        return clienteDetalleDTO;
    }
}
