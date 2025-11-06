package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorMovimientoCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorMovimientoDTO;
import back.solicitudes.Models.ContenedorMovimiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "default")
public interface ContenedorMovimientoMapper {

    ContenedorMovimientoMapper INSTANCE = Mappers.getMapper(ContenedorMovimientoMapper.class);

    /**
     * Convierte un DTO de creación a una Entidad.
     * La fecha se debe poner en el servicio.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contenedor.id", source = "contenedorId")
    @Mapping(target = "fecha", ignore = true)
    ContenedorMovimiento toEntity(ContenedorMovimientoCreacionDTO dto);

    /**
     * Convierte una Entidad a un DTO de lectura.
     */
    @Mapping(target = "contenedorId", source = "contenedor.id")
    ContenedorMovimientoDTO toDTO(ContenedorMovimiento movimiento);

    /**
     * Convierte una lista de Entidades a una lista de DTOs.
     */
    List<ContenedorMovimientoDTO> toDTO(List<ContenedorMovimiento> movimientos);
}