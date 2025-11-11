package back.rutas.Mappers.Ruta;

import back.rutas.DTOs.Ruta.RutaDetalleGetDTO;
import back.rutas.DTOs.Ruta.RutaGetDTO;
import back.rutas.DTOs.Ruta.RutaPostDTO;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.Ruta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", uses = {TramoMapper.class})
public interface RutaMapper {

    RutaMapper INSTANCE = Mappers.getMapper(RutaMapper.class);
    RutaGetDTO toGetDTO(Ruta ruta);

    Ruta toEntity(RutaPostDTO dto);

    List<RutaGetDTO> toGetDTOList(List<Ruta> rutas);

    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "tramos", source = "tramos")
    RutaDetalleGetDTO toDetalleGetDTO(Ruta ruta);
}

