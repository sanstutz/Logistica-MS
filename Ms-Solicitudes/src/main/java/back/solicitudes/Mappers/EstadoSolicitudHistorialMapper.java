package back.solicitudes.Mappers;

import back.solicitudes.DTOs.solicitud.EstadoSolicitudHistorialCreacionDTO;
import back.solicitudes.DTOs.solicitud.EstadoSolicitudHistorialDTO;
import back.solicitudes.Models.EstadoSolicitudHistorial;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "default")
public interface EstadoSolicitudHistorialMapper {

    EstadoSolicitudHistorialMapper INSTANCE = Mappers.getMapper(EstadoSolicitudHistorialMapper.class);

    /**
     * Convierte un DTO de creación a una Entidad.
     * Las fechas DEBEN asignarse en el servicio.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "solicitud.id", source = "solicitudId")
    @Mapping(target = "estado.id", source = "estadoId")
    @Mapping(target = "fechaInicio", ignore = true)
    @Mapping(target = "fechaFin", ignore = true)
    EstadoSolicitudHistorial toEntity(EstadoSolicitudHistorialCreacionDTO dto);

    /**
     * Convierte una Entidad a un DTO de lectura.
     */
    @Mapping(target = "solicitudId", source = "solicitud.id")
    @Mapping(target = "estadoNombre", expression = "java(historial.getEstado() != null ? historial.getEstado().getNombre() : \"Estado desconocido\")")
    EstadoSolicitudHistorialDTO toDTO(EstadoSolicitudHistorial historial);

    /**
     * Convierte una lista de Entidades a una lista de DTOs.
     */
    List<EstadoSolicitudHistorialDTO> toDTOList(List<EstadoSolicitudHistorial> historiales);
}