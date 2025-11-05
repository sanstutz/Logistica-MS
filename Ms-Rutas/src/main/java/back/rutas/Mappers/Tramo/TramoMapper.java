package back.rutas.Mappers.Tramo;

import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.Mappers.EstadoTramo.EstadoTramoMapper;
import back.rutas.Mappers.TipoTramo.TipoTramoMapper;
import back.rutas.Models.Tramo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {EstadoTramoMapper.class, TipoTramoMapper.class})
public interface TramoMapper {

    @Mapping(target = "tipo", source = "tipo")
    @Mapping(target = "estado", source = "estado")
    TramoGetDTO toDTO(Tramo tramo);
}
