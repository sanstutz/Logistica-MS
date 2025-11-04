package back.solicitudes.Mappers;

import back.solicitudes.DTOs.SolicitudResumenDTO;
import back.solicitudes.Models.Solicitud;

import java.util.List;

public class SolicitudMapper {
    public static SolicitudResumenDTO solicitudToSolicitudResumenDTO(Solicitud solicitud) {
        if (solicitud == null) {
            return null;
        }
        SolicitudResumenDTO dto = new SolicitudResumenDTO();
        dto.setId(solicitud.getId());
        dto.setNumeroSerial(solicitud.getNumeroSerial());
        dto.setEstadoNombre(solicitud.getEstado().getNombre());
        dto.setOrigenDireccion(solicitud.getOrigenDireccion());
        dto.setDestinoDireccion(solicitud.getDestinoDireccion());
        dto.setCostoEstimado(solicitud.getCostoEstimado());
        dto.setCostoFinal(solicitud.getCostoFinal());
        dto.setFechaSolicitud(solicitud.getFechaSolicitud());
        return dto;
    }

    public static List<SolicitudResumenDTO> solicitudToSolicitudResumenDTO(List<Solicitud> solicitudes) {
        if (solicitudes == null) {
            return null;
        }

        return solicitudes.stream()
                .map(SolicitudMapper::solicitudToSolicitudResumenDTO)
                .toList();
    }
}
