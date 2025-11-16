package back.depositos.msdepositos.Mappers;

import back.depositos.msdepositos.DTOs.request.DepositoRequestDTO;
import back.depositos.msdepositos.DTOs.response.DepositoConContenedoresDTO;
import back.depositos.msdepositos.DTOs.response.DepositoDisponibleDTO;
import back.depositos.msdepositos.DTOs.response.DepositoResponseDTO;
import back.depositos.msdepositos.Models.Deposito;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = {CiudadMapper.class})
public interface DepositoMapper {

    // Request -> Entity (ignorar id y ciudad, se resuelve en service con ciudadId)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ciudad", ignore = true)
    Deposito toEntity(DepositoRequestDTO dto);

    // Entity -> Response (mapea ciudad completa usando CiudadMapper)
    DepositoResponseDTO toResponseDTO(Deposito entity);

    DepositoConContenedoresDTO toResponseWithContenedoresDTO(Deposito entity);

    List<DepositoResponseDTO> toResponseDTOList(List<Deposito> entities);

    // Update parcial ignorando nulls del DTO
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ciudad", ignore = true)
    void updateEntityFromDTO(DepositoRequestDTO dto, @MappingTarget Deposito entity);

    List<DepositoDisponibleDTO> toDisponibleDTO(List<Deposito> entities);
}