package back.rutas.Mappers.EstadoRuta;

import back.rutas.DTOs.EstadoRuta.EstadoRutaDTO;
import back.rutas.Models.EstadoRuta;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EstadoRutaMapper {
    EstadoRutaDTO toDTO(EstadoRuta estadoRuta);
    EstadoRuta toEntity(EstadoRutaDTO estadoRutaDTO);
}

