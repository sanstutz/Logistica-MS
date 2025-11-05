package back.tarifas.mstarifas.Mappers;

import back.tarifas.mstarifas.DTOs.TarifaCamionCreacionDTO;
import back.tarifas.mstarifas.DTOs.TarifaCamionDTO;
import back.tarifas.mstarifas.models.TarifaCamion;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring") // Le dice a MapStruct que genere un Component de Spring
public interface TarifaCamionMapper {

    // Genera: TarifaCamion -> TarifaCamionDTO
    TarifaCamionDTO toDTO(TarifaCamion tarifaCamion);

    // Genera: TarifaCamionCreacionDTO -> TarifaCamion
    TarifaCamion toEntity(TarifaCamionCreacionDTO dto);

    // Genera: List<TarifaCamion> -> List<TarifaCamionDTO>
    List<TarifaCamionDTO> toDTOList(List<TarifaCamion> tarifaCamiones);
}