package back.tarifas.mstarifas.Mappers;

import back.tarifas.mstarifas.DTOs.CalculoCostoDTO;
import back.tarifas.mstarifas.models.CalculoCosto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CalculoCostoMapper {

    CalculoCostoDTO toDTO(CalculoCosto calculo);

    List<CalculoCostoDTO> toDTOList(List<CalculoCosto> calculos);
}