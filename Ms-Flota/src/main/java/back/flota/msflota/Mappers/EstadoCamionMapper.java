package back.flota.msflota.Mappers;

import back.flota.msflota.DTOs.estadoCamion.EstadoCamionDTO;
import back.flota.msflota.models.EstadoCamion;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface EstadoCamionMapper {

    EstadoCamionMapper INSTANCE = Mappers.getMapper(EstadoCamionMapper.class);

    EstadoCamionDTO estadoCamionToEstadoCamionDTO(EstadoCamion estadoCamion);

    EstadoCamion estadoCamionDTOToEstadoCamion(EstadoCamionDTO dto);

    List<EstadoCamionDTO> estadoCamionToEstadoCamionDTO(List<EstadoCamion> estadoCamiones);
}
