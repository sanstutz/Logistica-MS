package back.tarifas.mstarifas.Mappers;

import back.tarifas.mstarifas.DTOs.CalculoCostoCreacionDTO;
import back.tarifas.mstarifas.DTOs.CalculoCostoDTO;
import back.tarifas.mstarifas.models.CalculoCosto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CalculoCostoMapper {

    CalculoCostoDTO toDTO(CalculoCosto calculo);

    // MapStruct mapeará automáticamente todos los campos con el mismo nombre.
    // Ignorará 'id' y 'fechaCalculo' porque no están en el DTO de creación.
    // ¡Esto es perfecto! El Servicio se encargará de poner la fecha.
    CalculoCosto toEntity(CalculoCostoCreacionDTO dto);

    List<CalculoCostoDTO> toDTOList(List<CalculoCosto> calculos);
}