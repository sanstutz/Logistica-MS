package back.rutas.Mappers.Tramo;

import back.rutas.DTOs.Tramo.TramoDetalleDTO;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.Models.Tramo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TramoMapper {
    TramoMapper INSTANCE = Mappers.getMapper(TramoMapper.class);


    TramoGetDTO toDTO(Tramo tramo);
    List<TramoGetDTO> toDTO(List<Tramo> tramos);

    @Mapping(target = "ruta", ignore = true)
    TramoDetalleDTO toDetalleDTO(Tramo tramo);
}
