package back.flota.msflota.Mappers;

import back.flota.msflota.DTOs.camion.*;
import back.flota.msflota.models.Camion;
import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.models.Transportista;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CamionMapper {

    @Mapping(target = "estadoId", source = "estado.id")
    @Mapping(target = "estadoNombre", source = "estado.nombre")
    @Mapping(target = "transportistaId", source = "transportista.id")
    @Mapping(target = "transportistaNombre", source = "transportista.nombre")
    @Mapping(target = "transportistaApellido", source = "transportista.apellido")
    CamionDTO toDTO(Camion camion);

    CamionSimpleDTO toSimpleDTO(Camion camion);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", source = "estadoId", qualifiedByName = "mapEstado")
    @Mapping(target = "transportista", source = "transportistaId", qualifiedByName = "mapTransportista")
    Camion toEntity(CamionCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "estado", source = "estadoId", qualifiedByName = "mapEstado")
    @Mapping(target = "transportista", source = "transportistaId", qualifiedByName = "mapTransportista")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(CamionUpdateDTO dto, @MappingTarget Camion camion);

    @Named("mapEstado")
    default EstadoCamion mapEstado(Long estadoId) {
        if (estadoId == null) {
            return null;
        }
        return EstadoCamion.builder().id(estadoId).build();
    }

    @Named("mapTransportista")
    default Transportista mapTransportista(UUID transportistaId) {
        if (transportistaId == null) {
            return null;
        }
        return Transportista.builder().id(transportistaId).build();
    }
}

