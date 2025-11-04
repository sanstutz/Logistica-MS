package back.solicitudes.Mappers;

import back.solicitudes.DTOs.ContenedorResumenDTO;
import back.solicitudes.Models.Contenedor;

import java.util.List;

public class ContenedorMapper {

    public static ContenedorResumenDTO contenedorToContenedorResumenDTO(Contenedor contenedor) {
        if (contenedor == null) {
            return null;
        }
        ContenedorResumenDTO dto = new ContenedorResumenDTO();
        dto.setId(contenedor.getId());
        dto.setIdentificadorUnico(contenedor.getIdentificadorUnico());
        dto.setVolumen(contenedor.getVolumen());
        dto.setEstadoNombre(contenedor.getEstado().getNombre());
        dto.setPeso(contenedor.getPeso());
        return dto;
    }

    public static List<ContenedorResumenDTO> contenedorToResumenDTO(List<Contenedor> contenedor) {
        if (contenedor == null) {
            return null;
        }
        return contenedor.stream()
                .map(ContenedorMapper::contenedorToContenedorResumenDTO)
                .toList();
    }
}
