package back.rutas.Mappers.TipoTramo;

import back.rutas.DTOs.TipoTramo.TipoTramoDTO;
import back.rutas.Models.TipoTramo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TipoTramoMapper {
    TipoTramoDTO toDTO(TipoTramo tipoTramo);
    TipoTramo toEntity(TipoTramoDTO tipoTramoDTO);
}
