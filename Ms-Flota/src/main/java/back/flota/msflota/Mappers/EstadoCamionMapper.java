package back.flota.msflota.Mappers;

import back.flota.msflota.DTOs.estadoCamion.EstadoCamionDTO;
import back.flota.msflota.models.EstadoCamion;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EstadoCamionMapper {

    EstadoCamionDTO toDTO(EstadoCamion estadoCamion);

    EstadoCamion toEntity(EstadoCamionDTO dto);
}

