package back.flota.msflota.Mappers;

import back.flota.msflota.DTOs.camion.*;
import back.flota.msflota.models.Camion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(uses = {EstadoCamionMapper.class, TransportistaMapper.class})
public interface CamionMapper {

    CamionMapper INSTANCE = Mappers.getMapper(CamionMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "transportista", ignore = true)
    Camion camionCreacionDTOToCamion(CamionCreateDTO dto);

    @Mapping(target = "estado", source = "estado.nombre")
    @Mapping(target = "TransportistaSimpleDTO", source = "transportista")
    CamionDetalleDTO camionToCamionDetalleDTO(Camion camion);

    @Mapping(target = "estado", source = "estado.nombre")
    @Mapping(target = "transportistaId", source = "transportista.id")
    CamionDTO camionToCamionDTO(Camion camion);

    @Mapping(target = "estado", source = "estado.nombre")
    @Mapping(target = "transportistaId", source = "transportista.id")
    List<CamionDTO> camionToCamionDTO(List<Camion> camiones);

    CamionSimpleDTO camionToCamionSimpleDTO(Camion camion);

    List<CamionSimpleDTO> camionToCamionSimpleDTO(List<Camion> camiones);
}
