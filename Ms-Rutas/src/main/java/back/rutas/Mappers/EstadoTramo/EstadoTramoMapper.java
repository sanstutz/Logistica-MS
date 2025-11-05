package back.rutas.Mappers.EstadoTramo;

import back.rutas.DTOs.EstadoTramo.EstadoTramoDTO;
import back.rutas.Models.EstadoTramo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EstadoTramoMapper {
    EstadoTramoDTO toDTO(EstadoTramo estadoTramo);
    EstadoTramo toEntity(EstadoTramoDTO estadoTramoDTO);
}
