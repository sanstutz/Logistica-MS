package back.solicitudes.Services;

import back.solicitudes.Models.EstadoSolicitud;
import back.solicitudes.Repositories.EstadoSolicitudRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class EstadoSolicitudService {
    @Autowired
    private EstadoSolicitudRepository estadoSolicitudRepository;

    public List<EstadoSolicitud> findAll() {
        return estadoSolicitudRepository.findAll();
    }

    public EstadoSolicitud findById(Long id) {
        return estadoSolicitudRepository.findById(id).orElse(null);
    }

    public EstadoSolicitud save(EstadoSolicitud estadoSolicitud) {
        return estadoSolicitudRepository.save(estadoSolicitud);
    }

    public void deleteById(Long id) {
        estadoSolicitudRepository.deleteById(id);
    }


}
