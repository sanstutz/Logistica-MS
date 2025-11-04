package back.solicitudes.Mappers;

import back.solicitudes.DTOs.solicitud.EstadoSolicitudHistorialCreacionDTO;
import back.solicitudes.DTOs.solicitud.EstadoSolicitudHistorialDTO;
import back.solicitudes.Models.EstadoSolicitud;
import back.solicitudes.Models.EstadoSolicitudHistorial;
import back.solicitudes.Models.Solicitud;

import java.util.List;

public class EstadoSolicitudHistorialMapper {

    /**
     * Convierte un DTO de creación a una Entidad.
     * Las fechas DEBEN asignarse en el servicio.
     */
    public static EstadoSolicitudHistorial toEntity(EstadoSolicitudHistorialCreacionDTO dto) {
        if (dto == null) {
            return null;
        }
        EstadoSolicitudHistorial historial = new EstadoSolicitudHistorial();

        // Asignamos los "proxies" de las relaciones
        if (dto.getSolicitudId() != null) {
            Solicitud solicitud = new Solicitud();
            solicitud.setId(dto.getSolicitudId());
            historial.setSolicitud(solicitud);
        }

        if (dto.getEstadoId() != null) {
            EstadoSolicitud estado = new EstadoSolicitud();
            estado.setId(dto.getEstadoId());
            historial.setEstado(estado);
        }

        // El servicio debe hacer:
        // 1. historial.setFechaInicio(LocalDateTime.now());
        // 2. Buscar el historial anterior y ponerle fechaFin.
        return historial;
    }

    /**
     * Convierte una Entidad a un DTO de lectura.
     */
    public static EstadoSolicitudHistorialDTO toDTO(EstadoSolicitudHistorial historial) {
        if (historial == null) {
            return null;
        }
        EstadoSolicitudHistorialDTO dto = new EstadoSolicitudHistorialDTO();
        dto.setId(historial.getId());
        dto.setFechaInicio(historial.getFechaInicio());
        dto.setFechaFin(historial.getFechaFin());

        // Aplanamos las relaciones
        if (historial.getSolicitud() != null) {
            dto.setSolicitudId(historial.getSolicitud().getId());
        }

        if (historial.getEstado() != null) {
            dto.setEstadoNombre(historial.getEstado().getNombre());
        } else {
            dto.setEstadoNombre("Estado desconocido");
        }

        return dto;
    }

    /**
     * Convierte una lista de Entidades a una lista de DTOs.
     */
    public static List<EstadoSolicitudHistorialDTO> toDTOList(List<EstadoSolicitudHistorial> historiales) {
        if (historiales == null) {
            return null;
        }
        return historiales.stream()
                .map(EstadoSolicitudHistorialMapper::toDTO)
                .toList();
    }
}