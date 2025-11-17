package back.solicitudes.Services;

import back.solicitudes.DTOs.solicitud.EstadoSolicitudHistorialCreacionDTO;
import back.solicitudes.Models.EstadoSolicitudHistorial;
import back.solicitudes.Repositories.EstadoSolicitudHistorialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EstadoSolicitudHistorialService {

    private static final Logger log = LoggerFactory.getLogger(EstadoSolicitudHistorialService.class);

    @Autowired
    private EstadoSolicitudHistorialRepository estadoSolicitudHistorialRepository;

    public List<EstadoSolicitudHistorial> findAll() {
        log.info("Obteniendo lista de todos los historiales de estado");
        List<EstadoSolicitudHistorial> historiales = estadoSolicitudHistorialRepository.findAll();
        log.debug("Se encontraron {} historiales de estado", historiales.size());
        return historiales;
    }

    public EstadoSolicitudHistorial findById(UUID id) {
        log.info("Buscando historial de estado con ID: {}", id);
        EstadoSolicitudHistorial historial = estadoSolicitudHistorialRepository.findById(id).orElse(null);
        if (historial == null) {
            log.warn("Historial de estado no encontrado con ID: {}", id);
        }
        return historial;
    }

    public EstadoSolicitudHistorial save(EstadoSolicitudHistorialCreacionDTO historial) {
        log.info("Guardando nuevo historial de estado para solicitud ID: {}", historial.getSolicitud().getId());
        EstadoSolicitudHistorial estadoSolicitudHistorial = new EstadoSolicitudHistorial();
        estadoSolicitudHistorial.setSolicitud(historial.getSolicitud());
        estadoSolicitudHistorial.setEstado(historial.getEstado());
        estadoSolicitudHistorial.setFechaInicio(LocalDateTime.now());
        EstadoSolicitudHistorial saved = estadoSolicitudHistorialRepository.save(estadoSolicitudHistorial);
        log.debug("Historial de estado guardado con ID: {} - Estado: {}", saved.getId(), saved.getEstado());
        return saved;
    }

    public EstadoSolicitudHistorial update(UUID id, EstadoSolicitudHistorial estadoSolicitudHistorialDetails) {
        log.info("Actualizando historial de estado con ID: {}", id);
        EstadoSolicitudHistorial estadoSolicitudHistorial = estadoSolicitudHistorialRepository.findById(id).orElse(null);
        if (estadoSolicitudHistorial != null) {
            estadoSolicitudHistorial.setSolicitud(estadoSolicitudHistorialDetails.getSolicitud());
            estadoSolicitudHistorial.setEstado(estadoSolicitudHistorialDetails.getEstado());
            estadoSolicitudHistorial.setFechaFin(estadoSolicitudHistorialDetails.getFechaFin());
            estadoSolicitudHistorial.setFechaInicio(estadoSolicitudHistorialDetails.getFechaInicio());
            EstadoSolicitudHistorial updated = estadoSolicitudHistorialRepository.save(estadoSolicitudHistorial);
            log.info("Historial de estado actualizado exitosamente con ID: {}", updated.getId());
            return updated;
        }
        log.warn("No se pudo actualizar el historial de estado, ID no encontrado: {}", id);
        return null;
    }

    public void deleteById(UUID id) {
        log.info("Eliminando historial de estado con ID: {}", id);
        estadoSolicitudHistorialRepository.deleteById(id);
        log.debug("Historial de estado eliminado con ID: {}", id);
    }
}
