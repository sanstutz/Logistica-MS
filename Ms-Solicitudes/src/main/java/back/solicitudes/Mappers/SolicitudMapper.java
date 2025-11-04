package back.solicitudes.Mappers;

import back.solicitudes.DTOs.solicitud.SolicitudCreacionDTO;
import back.solicitudes.DTOs.solicitud.SolicitudDetalleDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoSolicitud;
import back.solicitudes.Models.Solicitud;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class SolicitudMapper {
    public static SolicitudResumenDTO solicitudToSolicitudResumenDTO(Solicitud solicitud) {
        if (solicitud == null) {
            return null;
        }
        SolicitudResumenDTO dto = new SolicitudResumenDTO();
        dto.setId(solicitud.getId());
        dto.setNumeroSerial(solicitud.getNumeroSerial());

        EstadoSolicitud estado = solicitud.getEstado();
        dto.setEstadoNombre(estado != null ? estado.getNombre() : "Sin estado");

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

    public static Solicitud toEntity(SolicitudCreacionDTO dto) {
        if (dto == null) {
            return null;
        }
        Solicitud solicitud = new Solicitud();

        if (dto.getClienteId() != null) {
            Cliente cliente = new Cliente();
            cliente.setId(dto.getClienteId());
            solicitud.setCliente(cliente);
        }

        if (dto.getContenedorId() != null) {
            Contenedor contenedor = new Contenedor();
            contenedor.setId(dto.getContenedorId());
            solicitud.setContenedor(contenedor);
        }

        solicitud.setOrigenDireccion(dto.getOrigenDireccion());
        solicitud.setOrigenLat(dto.getOrigenLat());
        solicitud.setOrigenLng(dto.getOrigenLng());
        solicitud.setDestinoDireccion(dto.getDestinoDireccion());
        solicitud.setDestinoLat(dto.getDestinoLat());
        solicitud.setDestinoLng(dto.getDestinoLng());
        solicitud.setRutaId(dto.getRutaId());

        // El servicio se encargará de rellenar esto:
        solicitud.setFechaSolicitud(LocalDateTime.now());
        solicitud.setNumeroSerial(UUID.randomUUID().toString());

        return solicitud;
    }

    public static SolicitudDetalleDTO toDetalleDTO(Solicitud solicitud) {
        if (solicitud == null) {
            return null;
        }
        SolicitudDetalleDTO dto = new SolicitudDetalleDTO();
        dto.setId(solicitud.getId());
        dto.setNumeroSerial(solicitud.getNumeroSerial());

        // --- Aquí llamamos estáticamente a los otros mappers ---
        if (solicitud.getCliente() != null) {
            dto.setCliente(ClienteMapper.clienteToClienteDTO(solicitud.getCliente()));
        }
        if (solicitud.getContenedor() != null) {
            dto.setContenedor(ContenedorMapper.contenedorToContenedorResumenDTO(solicitud.getContenedor()));
        }

        dto.setOrigenDireccion(solicitud.getOrigenDireccion());
        dto.setOrigenLat(solicitud.getOrigenLat());
        dto.setOrigenLng(solicitud.getOrigenLng());
        dto.setDestinoDireccion(solicitud.getDestinoDireccion());
        dto.setDestinoLat(solicitud.getDestinoLat());
        dto.setDestinoLng(solicitud.getDestinoLng());
        dto.setFechaSolicitud(solicitud.getFechaSolicitud());
        dto.setCostoEstimado(solicitud.getCostoEstimado());
        dto.setTiempoEstimadoMin(solicitud.getTiempoEstimadoMin());
        dto.setCostoFinal(solicitud.getCostoFinal());
        dto.setTiempoRealMin(solicitud.getTiempoRealMin());
        dto.setRutaId(solicitud.getRutaId());

        EstadoSolicitud estado = solicitud.getEstado();
        dto.setEstadoNombre(estado != null ? estado.getNombre() : "Sin estado");

        return dto;
    }
}