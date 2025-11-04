package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorLocalizacionCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorLocalizacionDTO;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.ContenedorLocalizacion;

import java.time.LocalDateTime;
import java.util.List;

public class ContenedorLocalizacionMapper {

    /**
     * Convierte un DTO de creación a una Entidad.
     * La fecha de registro se debe poner en el servicio.
     */
    public static ContenedorLocalizacion toEntity(ContenedorLocalizacionCreacionDTO dto) {
        if (dto == null) {
            return null;
        }
        ContenedorLocalizacion localizacion = new ContenedorLocalizacion();
        localizacion.setTipo(dto.getTipo());
        localizacion.setReferenciaId(dto.getReferenciaId());
        localizacion.setDescripcion(dto.getDescripcion());
        localizacion.setLat(dto.getLat());
        localizacion.setLng(dto.getLng());

        // Asignamos el "proxy" del contenedor
        if (dto.getContenedorId() != null) {
            Contenedor contenedor = new Contenedor();
            contenedor.setId(dto.getContenedorId());
            localizacion.setContenedor(contenedor);
        }

        // El servicio debe hacer: localizacion.setFechaRegistro(LocalDateTime.now());
        return localizacion;
    }

    /**
     * Convierte una Entidad a un DTO de lectura.
     */
    public static ContenedorLocalizacionDTO toDTO(ContenedorLocalizacion localizacion) {
        if (localizacion == null) {
            return null;
        }
        ContenedorLocalizacionDTO dto = new ContenedorLocalizacionDTO();
        dto.setId(localizacion.getId());
        dto.setTipo(localizacion.getTipo());
        dto.setReferenciaId(localizacion.getReferenciaId());
        dto.setDescripcion(localizacion.getDescripcion());
        dto.setLat(localizacion.getLat());
        dto.setLng(localizacion.getLng());
        dto.setFechaRegistro(localizacion.getFechaRegistro());

        // Aplanamos la relación
        if (localizacion.getContenedor() != null) {
            dto.setContenedorId(localizacion.getContenedor().getId());
        }

        return dto;
    }

    /**
     * Convierte una lista de Entidades a una lista de DTOs.
     */
    public static List<ContenedorLocalizacionDTO> toDTOList(List<ContenedorLocalizacion> localizaciones) {
        if (localizaciones == null) {
            return null;
        }
        return localizaciones.stream()
                .map(ContenedorLocalizacionMapper::toDTO)
                .toList();
    }
}