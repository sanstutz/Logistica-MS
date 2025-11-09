package back.solicitudes.Mappers;

import back.solicitudes.DTOs.cliente.ClienteCreacionDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.cliente.ClienteDetalleDTO;
import back.solicitudes.DTOs.cliente.ClienteResumenDTO;
import back.solicitudes.Models.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "default")
public interface ClienteMapper {

    ClienteMapper INSTANCE = Mappers.getMapper(ClienteMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contenedores", ignore = true)
    @Mapping(target = "solicitudes", ignore = true)
    Cliente clienteCreacionDTOToCliente(ClienteCreacionDTO clienteDTO);

    @Mapping(target = "contenedores", source = "contenedores")
    @Mapping(target = "solicitudes", source = "solicitudes")
    ClienteDetalleDTO clienteToClienteDetalleDTO(Cliente cliente);

    ClienteDTO clienteToClienteDTO(Cliente cliente);
    List<ClienteDTO> clienteToClienteDTO(List<Cliente> clientes);

    ClienteResumenDTO clienteToClienteResumenDTO(Cliente cliente);


}
