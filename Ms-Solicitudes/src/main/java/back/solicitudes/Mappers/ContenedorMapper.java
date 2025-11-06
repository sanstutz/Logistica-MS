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

    @Mapping(target = "estadoNombre", expression = "java(contenedor.getEstado() != null ? contenedor.getEstado().getNombre() : \"Sin estado\")")
    ContenedorResumenDTO contenedorToContenedorResumenDTO(Contenedor contenedor);

    List<ContenedorResumenDTO> contenedorToResumenDTO(List<Contenedor> contenedores);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente.id", source = "clienteId")
    @Mapping(target = "estado.id", source = "estadoId")
    @Mapping(target = "solicitud", ignore = true)
    Contenedor toEntity(ContenedorCreacionDTO dto);

    @Mapping(target = "estadoNombre", expression = "java(contenedor.getEstado() != null ? contenedor.getEstado().getNombre() : \"Sin estado\")")
    @Mapping(target = "cliente", source = "cliente")
    @Mapping(target = "solicitud", source = "solicitud")
    ContenedorDetalleDTO toDetalleDTO(Contenedor contenedor);
}