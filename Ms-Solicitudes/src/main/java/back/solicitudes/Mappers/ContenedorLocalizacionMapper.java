package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorLocalizacionCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorLocalizacionDTO;
import back.solicitudes.Models.ContenedorLocalizacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface ContenedorLocalizacionMapper {

    ContenedorLocalizacionMapper INSTANCE = Mappers.getMapper(ContenedorLocalizacionMapper.class);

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
    List<ContenedorLocalizacionDTO> toDTO(List<ContenedorLocalizacion> localizaciones);
}