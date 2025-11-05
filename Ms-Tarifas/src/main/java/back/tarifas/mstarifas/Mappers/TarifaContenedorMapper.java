package back.tarifas.mstarifas.Mappers;

import back.tarifas.mstarifas.DTOs.TarifaContenedorCreacionDTO;
import back.tarifas.mstarifas.DTOs.TarifaContenedorDTO;
import back.tarifas.mstarifas.models.TarifaContenedor;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TarifaContenedorMapper {

    TarifaContenedorDTO toDTO(TarifaContenedor tarifaContenedor);

    TarifaContenedor toEntity(TarifaContenedorCreacionDTO dto);

    List<TarifaContenedorDTO> toDTOList(List<TarifaContenedor> tarifaContenedores);
}