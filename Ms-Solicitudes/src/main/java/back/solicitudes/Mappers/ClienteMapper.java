package back.solicitudes.Mappers;

import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.Models.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ContenedorMapper.class, SolicitudMapper.class})
public interface ClienteMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contenedores", ignore = true)
    @Mapping(target = "solicitudes", ignore = true)
    Cliente clienteCreacionDTOToCliente(ClienteCreacionDTO clienteDTO);

    ClienteDTO clienteToClienteDTO(Cliente cliente);

    List<ClienteDTO> clienteToClienteDTO(List<Cliente> clientes);

    @Mapping(target = "contenedores", source = "contenedores")
    @Mapping(target = "solicitudes", source = "solicitudes")
    ClienteDetalleDTO clienteToClienteDetalleDTO(Cliente cliente);
}
