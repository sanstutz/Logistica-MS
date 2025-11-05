package back.rutas.Mappers.Ruta;

import back.rutas.DTOs.Ruta.RutaDetalleGetDTO;
import back.rutas.DTOs.Ruta.RutaGetDTO;
import back.rutas.Mappers.EstadoRuta.EstadoRutaMapper;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.Ruta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {EstadoRutaMapper.class, TramoMapper.class})
public interface RutaMapper {

    @Mapping(target = "estado", source = "estado")
    RutaGetDTO toGetDTO(Ruta ruta);

    List<RutaGetDTO> toGetDTOList(List<Ruta> rutas);

    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "tramos", source = "tramos")
    RutaDetalleGetDTO toDetalleGetDTO(Ruta ruta);
}

