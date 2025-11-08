package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDetalleDTO;
import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.Models.Contenedor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "default")
public interface ContenedorMapper {

    ContenedorMapper INSTANCE = Mappers.getMapper(ContenedorMapper.class);
    ContenedorResumenDTO contenedorToContenedorResumenDTO(Contenedor contenedor);

    List<ContenedorResumenDTO> contenedorToResumenDTO(List<Contenedor> contenedores);

    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "solicitudId", source = "solicitud.id")
    ContenedorDetalleDTO toDetalleDTO(Contenedor contenedor);
}