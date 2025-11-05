package back.tarifas.mstarifas.Mappers;

import back.tarifas.mstarifas.DTOs.TarifaDepositoCreacionDTO;
import back.tarifas.mstarifas.DTOs.TarifaDepositoDTO;
import back.tarifas.mstarifas.models.TarifaDeposito;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TarifaDepositoMapper {

    TarifaDepositoDTO toDTO(TarifaDeposito tarifaDeposito);

    TarifaDeposito toEntity(TarifaDepositoCreacionDTO dto);

    List<TarifaDepositoDTO> toDTOList(List<TarifaDeposito> tarifaDepositos);
}