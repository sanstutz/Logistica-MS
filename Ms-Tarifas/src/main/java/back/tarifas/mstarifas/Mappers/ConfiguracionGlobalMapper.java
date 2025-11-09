package back.tarifas.mstarifas.Mappers;

import back.tarifas.mstarifas.DTOs.ConfiguracionGlobalCreacionDTO;
import back.tarifas.mstarifas.DTOs.ConfiguracionGlobalDTO;
import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ConfiguracionGlobalMapper {

    ConfiguracionGlobalDTO toDTO(ConfiguracionGlobal config);

    ConfiguracionGlobal toEntity(ConfiguracionGlobalCreacionDTO dto);
    
    List<ConfiguracionGlobalDTO> toDTOList(List<ConfiguracionGlobal> configs);
}