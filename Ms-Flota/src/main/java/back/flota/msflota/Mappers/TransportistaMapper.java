package back.flota.msflota.Mappers;

import back.flota.msflota.DTOs.transportista.*;
import back.flota.msflota.models.Camion;
import back.flota.msflota.models.Transportista;
import org.mapstruct.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransportistaMapper {

    @Mapping(target = "camionesIds", expression = "java(mapCamionesIds(transportista.getCamiones()))")
    TransportistaDTO toDTO(Transportista transportista);

    TransportistaSimpleDTO toSimpleDTO(Transportista transportista);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "camiones", ignore = true)
    Transportista toEntity(TransportistaCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "camiones", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(TransportistaUpdateDTO dto, @MappingTarget Transportista transportista);

    default List<UUID> mapCamionesIds(List<Camion> camiones) {
        if (camiones == null) {
            return null;
        }
        return camiones.stream()
                .map(Camion::getId)
                .collect(Collectors.toList());
    }
}
