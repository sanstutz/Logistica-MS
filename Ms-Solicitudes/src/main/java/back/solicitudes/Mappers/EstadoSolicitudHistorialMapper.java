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

    EstadoSolicitudHistorialDTO toDTO(EstadoSolicitudHistorial historial);
    List<EstadoSolicitudHistorialDTO> toDTOList(List<EstadoSolicitudHistorial> historiales);
}