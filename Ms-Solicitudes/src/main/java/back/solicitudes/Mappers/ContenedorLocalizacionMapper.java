package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorLocalizacionCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorLocalizacionDTO;
import back.solicitudes.Models.ContenedorLocalizacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContenedorLocalizacionMapper {

    /**
     * Convierte un DTO de creación a una Entidad.
     * La fecha de registro se debe poner en el servicio.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contenedor.id", source = "contenedorId")
    @Mapping(target = "fechaRegistro", ignore = true)
    ContenedorLocalizacion toEntity(ContenedorLocalizacionCreacionDTO dto);

    /**
     * Convierte una Entidad a un DTO de lectura.
     */
    @Mapping(target = "contenedorId", source = "contenedor.id")
    ContenedorLocalizacionDTO toDTO(ContenedorLocalizacion localizacion);

    /**
     * Convierte una lista de Entidades a una lista de DTOs.
     */
    List<ContenedorLocalizacionDTO> toDTOList(List<ContenedorLocalizacion> localizaciones);
}