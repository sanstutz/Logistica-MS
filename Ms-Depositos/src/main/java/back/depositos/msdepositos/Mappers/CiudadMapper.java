package back.depositos.msdepositos.Mappers;

import back.depositos.msdepositos.DTOs.request.CiudadRequestDTO;
import back.depositos.msdepositos.DTOs.response.CiudadResponseDTO;
import back.depositos.msdepositos.Models.Ciudad;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CiudadMapper {

    @Mapping(target = "id", ignore = true)
    Ciudad toEntity(CiudadRequestDTO dto);

    CiudadResponseDTO toCiudadResponseDTO(Ciudad entity);

    List<CiudadResponseDTO> toCiudadResponseDTOList(List<Ciudad> entities);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromDTO(CiudadRequestDTO dto, @MappingTarget Ciudad entity);
}
