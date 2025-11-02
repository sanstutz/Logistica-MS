package back.solicitudes.Services;

import back.solicitudes.Models.EstadoSolicitudHistorial;
import back.solicitudes.Repositories.EstadoSolicitudHistorialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class EstasdoSolicitudHistorialService {
    @Autowired
    private EstadoSolicitudHistorialRepository estadoSolicitudHistorialRepository;

    public List<EstadoSolicitudHistorial> findAll() {
        return estadoSolicitudHistorialRepository.findAll();
    }

    public EstadoSolicitudHistorial findById(UUID id) {
        return estadoSolicitudHistorialRepository.findById(id).orElse(null);
    }

    public EstadoSolicitudHistorial save(EstadoSolicitudHistorial estadoSolicitudHistorial) {
        return estadoSolicitudHistorialRepository.save(estadoSolicitudHistorial);
    }

    public EstadoSolicitudHistorial update(UUID id, EstadoSolicitudHistorial estadoSolicitudHistorialDetails) {
        EstadoSolicitudHistorial estadoSolicitudHistorial = estadoSolicitudHistorialRepository.findById(id).orElse(null);
        if (estadoSolicitudHistorial != null) {
            estadoSolicitudHistorial.setSolicitud(estadoSolicitudHistorialDetails.getSolicitud());
            estadoSolicitudHistorial.setEstado(estadoSolicitudHistorialDetails.getEstado());
            estadoSolicitudHistorial.setFechaFin(estadoSolicitudHistorialDetails.getFechaFin());
            estadoSolicitudHistorial.setFechaInicio(estadoSolicitudHistorialDetails.getFechaInicio());
            return estadoSolicitudHistorialRepository.save(estadoSolicitudHistorial);
        }
        return null;
    }

    public void deleteById(UUID id) {
        estadoSolicitudHistorialRepository.deleteById(id);
    }
}
