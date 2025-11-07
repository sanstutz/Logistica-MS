package back.flota.msflota.Mappers;

import back.flota.msflota.DTOs.transportista.*;
import back.flota.msflota.models.Transportista;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(uses = {CamionMapper.class})
public interface TransportistaMapper {

    TransportistaMapper INSTANCE = Mappers.getMapper(TransportistaMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "camiones", ignore = true)
    Transportista transportistaCreacionDTOToTransportista(TransportistaCreateDTO dto);

    @Mapping(target = "camiones", source = "camiones")
    TransportistaDetalleDTO transportistaToTransportistaDetalleDTO(Transportista transportista);

    TransportistaDTO transportistaToTransportistaDTO(Transportista transportista);

    List<TransportistaDTO> transportistaToTransportistaDTO(List<Transportista> transportistas);
}
