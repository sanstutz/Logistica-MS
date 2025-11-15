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

@Mapper(uses = {TramoMapper.class})
public interface RutaMapper {

    RutaMapper INSTANCE = Mappers.getMapper(RutaMapper.class);
    RutaGetDTO toGetDTO(Ruta ruta);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tramos", expression = "java(new java.util.ArrayList<>())")
    @Mapping(target = "cantidadTramos", constant = "0")
    @Mapping(target = "cantidadDepositos", constant = "0")
    @Mapping(target = "estado", expression = "java(back.rutas.Models.EstadoRuta.ESTIMADA)")
    @Mapping(target = "tiempoEstimado", constant = "0")
    @Mapping(target = "tiempoReal", constant = "0")
    @Mapping(target = "costoEstimado", constant = "0.0")
    @Mapping(target = "costoReal", constant = "0.0")
    Ruta toEntity(RutaPostDTO dto);

    List<RutaGetDTO> toGetDTOList(List<Ruta> rutas);

    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "tramos", source = "tramos")
    RutaDetalleGetDTO toDetalleGetDTO(Ruta ruta);
}

