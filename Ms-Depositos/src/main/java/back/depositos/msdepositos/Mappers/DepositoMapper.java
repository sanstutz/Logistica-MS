package back.depositos.msdepositos.Mappers;

import back.depositos.msdepositos.DTOs.request.DepositoRequestDTO;
import back.depositos.msdepositos.DTOs.response.DepositoResponseDTO;
import back.depositos.msdepositos.Models.Deposito;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * Mapper para convertir entre Deposito y sus DTOs
 */
@Mapper(
    componentModel = "spring"
)
public interface DepositoMapper {

    /**
     * Convierte un RequestDTO a una entidad Deposito
     * @param depositoRequestDTO DTO de entrada
     * @return Entidad Deposito
     */
    Deposito toEntity(DepositoRequestDTO depositoRequestDTO);

    /**
     * Convierte una entidad Deposito a un ResponseDTO
     * @param deposito Entidad
     * @return DTO de respuesta
     */
    DepositoResponseDTO toResponseDTO(Deposito deposito);

    /**
     * Convierte una lista de entidades a lista de ResponseDTO
     * @param depositos Lista de entidades
     * @return Lista de DTOs de respuesta
     */
    List<DepositoResponseDTO> toResponseDTOList(List<Deposito> depositos);

    /**
     * Actualiza una entidad existente con los datos del RequestDTO
     * @param depositoRequestDTO DTO con los nuevos datos
     * @param deposito Entidad a actualizar
     */
    void updateEntityFromDTO(DepositoRequestDTO depositoRequestDTO, @MappingTarget Deposito deposito);
}
