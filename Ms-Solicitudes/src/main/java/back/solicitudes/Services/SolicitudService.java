package back.solicitudes.Services;

import back.solicitudes.DTOs.solicitud.SolicitudCreacionDTO;
import back.solicitudes.DTOs.solicitud.SolicitudDetalleDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.Mappers.SolicitudMapper;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoSolicitudHistorial;
import back.solicitudes.Models.Solicitud;
import back.solicitudes.Repositories.SolicitudRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SolicitudService {

    @Autowired
    private SolicitudRepository solicitudRepository;

    // Métodos que retornan DTOs
    public List<SolicitudResumenDTO> findAllDTO() {
        List<Solicitud> solicitudes = solicitudRepository.findAll();
        return SolicitudMapper.INSTANCE.solicitudToSolicitudResumenDTO(solicitudes);
    }

    public SolicitudDetalleDTO findByIdDTO(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id).orElse(null);
        if (solicitud == null) {
            return null;
        }
        return SolicitudMapper.INSTANCE.toDetalleDTO(solicitud);
    }

    public SolicitudResumenDTO createSolicitud(SolicitudCreacionDTO dto) {
        Solicitud solicitud = SolicitudMapper.INSTANCE.toEntity(dto);
        Solicitud saved = solicitudRepository.save(solicitud);
        return SolicitudMapper.INSTANCE.solicitudToSolicitudResumenDTO(saved);
    }

    // Métodos legacy que retornan entidades
    public List<Solicitud> findAll() {
        return solicitudRepository.findAll();
    }

    public Solicitud save(Solicitud solicitud) {
        return solicitudRepository.save(solicitud);
    }

    public Solicitud findById(UUID id) {
        return solicitudRepository.findById(id).orElse(null);
    }

    public Solicitud update(UUID id, Solicitud solicitudDetails) {
        Solicitud solicitud = solicitudRepository.findById(id).orElse(null);
        if (solicitud != null) {
            solicitud.setCliente(solicitudDetails.getCliente());
            solicitud.setContenedor(solicitudDetails.getContenedor());
            solicitud.setFechaSolicitud(solicitudDetails.getFechaSolicitud());
            solicitud.setCostoFinal(solicitudDetails.getCostoFinal());
            solicitud.setCostoEstimado(solicitudDetails.getCostoEstimado());
            solicitud.setDestinoLat(solicitudDetails.getDestinoLat());
            solicitud.setDestinoLng(solicitudDetails.getDestinoLng());
            solicitud.setOrigenLat(solicitudDetails.getOrigenLat());
            solicitud.setOrigenLng(solicitudDetails.getOrigenLng());
            solicitud.setNumeroSerial(solicitudDetails.getNumeroSerial());
            solicitud.setEstado(solicitudDetails.getEstado());
            solicitud.setRutaId(solicitudDetails.getRutaId());
            solicitud.setTiempoRealMin(solicitudDetails.getTiempoRealMin());
            solicitud.setTiempoEstimadoMin(solicitudDetails.getTiempoEstimadoMin());
            solicitud.setDestinoDireccion(solicitudDetails.getDestinoDireccion());
            return solicitudRepository.save(solicitud);
        }
        return null;
    }

    public Solicitud partialUpdate(UUID id, Solicitud solicitudDetails) {
        Solicitud solicitud = solicitudRepository.findById(id).orElse(null);
        if (solicitud != null) {
            if (solicitudDetails.getCliente() != null) {
                solicitud.setCliente(solicitudDetails.getCliente());
            }
            if (solicitudDetails.getContenedor() != null) {
                solicitud.setContenedor(solicitudDetails.getContenedor());
            }
            if (solicitudDetails.getFechaSolicitud() != null) {
                solicitud.setFechaSolicitud(solicitudDetails.getFechaSolicitud());
            }
            if (solicitudDetails.getCostoFinal() != null) {
                solicitud.setCostoFinal(solicitudDetails.getCostoFinal());
            }
            if (solicitudDetails.getCostoEstimado() != null) {
                solicitud.setCostoEstimado(solicitudDetails.getCostoEstimado());
            }
            if (solicitudDetails.getDestinoLat() != null) {
                solicitud.setDestinoLat(solicitudDetails.getDestinoLat());
            }
            if (solicitudDetails.getDestinoLng() != null) {
                solicitud.setDestinoLng(solicitudDetails.getDestinoLng());
            }
            if (solicitudDetails.getOrigenLat() != null) {
                solicitud.setOrigenLat(solicitudDetails.getOrigenLat());
            }
            if (solicitudDetails.getOrigenLng() != null) {
                solicitud.setOrigenLng(solicitudDetails.getOrigenLng());
            }
            if (solicitudDetails.getNumeroSerial() != null) {
                solicitud.setNumeroSerial(solicitudDetails.getNumeroSerial());
            }
            if (solicitudDetails.getEstado() != null) {
                solicitud.setEstado(solicitudDetails.getEstado());
            }
            if (solicitudDetails.getRutaId() != null) {
                solicitud.setRutaId(solicitudDetails.getRutaId());
            }
            if (solicitudDetails.getTiempoRealMin() != null) {
                solicitud.setTiempoRealMin(solicitudDetails.getTiempoRealMin());
            }
            if (solicitudDetails.getTiempoEstimadoMin() != null) {
                solicitud.setTiempoEstimadoMin(solicitudDetails.getTiempoEstimadoMin());
            }
            if (solicitudDetails.getDestinoDireccion() != null) {
                solicitud.setDestinoDireccion(solicitudDetails.getDestinoDireccion());
            }
            return solicitudRepository.save(solicitud);
        }
        return null;
    }

    public void deleteById(UUID id) {
        solicitudRepository.deleteById(id);
    }


    public String[] getSeguimientoBySolicitudId(UUID id) {
        return null;
    }

    public Contenedor getContenedoresBySolicitudId(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id).orElse(null);
        if (solicitud != null) {
            return solicitud.getContenedor();
        }
        return null;
    }

    public Map<String, Object> getRutasBySolicitudId(UUID id) {

        // Implementación pendienteq
        return null;
    }

    public Solicitud updateState(UUID id, String estadoUpdate) {
        // Implementación pendiente
        return null;
    }

    public Solicitud updateRuta(UUID id, UUID rutaUpdate) {
        // Implementación pendiente
        return null;
    }

    public Solicitud updateCostosFinales(UUID id, Map<String, Object> costosFinalesUpdate) {
        // Implementación pendiente
        return null;
    }

    public Map<String, Object> getRutasTentativasBySolicitudId(UUID id) {
        // Implementación pendiente
        return null;
    }

    public List<EstadoSolicitudHistorial> getHistorialBySolicitudId(UUID id) {
        // Implementación pendiente
        return null;
    }
}
