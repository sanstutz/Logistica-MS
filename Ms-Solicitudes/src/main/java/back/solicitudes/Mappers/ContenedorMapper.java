package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorDTO;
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

    ContenedorResumenDTO toResumenDTO(Contenedor contenedor);

    List<ContenedorResumenDTO> toResumenDTO(List<Contenedor> contenedores);

    ContenedorDetalleDTO toDetalleDTO(Contenedor contenedor);
    List<ContenedorDetalleDTO> toDetalleDTO(List<Contenedor> contenedores);

    @Mapping(target = "solicitudId", source = "solicitud.id")
    @Mapping(target = "clienteId", source = "cliente.id")
    ContenedorDTO toContenedorDTO(Contenedor contenedor);

    @Mapping(target = "solicitudId", source = "solicitud.id")
    @Mapping(target = "clienteId", source = "cliente.id")
    List<ContenedorDTO> toContenedorDTO(List<Contenedor> contenedores);


}
