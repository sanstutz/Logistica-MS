package back.solicitudes.Services;

import back.solicitudes.Models.ContenedorLocalizacion;
import back.solicitudes.Repositories.ContenedorLocalizacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorLocalizacionService {

    private static final Logger log = LoggerFactory.getLogger(ContenedorLocalizacionService.class);

    @Autowired
    private ContenedorLocalizacionRepository contenedorLocalizacionRepository;

    public List<ContenedorLocalizacion> findAll() {
        log.info("Obteniendo lista de todas las localizaciones de contenedores");
        List<ContenedorLocalizacion> localizaciones = contenedorLocalizacionRepository.findAll();
        log.debug("Se encontraron {} localizaciones", localizaciones.size());
        return localizaciones;
    }

    public ContenedorLocalizacion findById(UUID id) {
        log.info("Buscando localización de contenedor con ID: {}", id);
        ContenedorLocalizacion localizacion = contenedorLocalizacionRepository.findById(id).orElse(null);
        if (localizacion == null) {
            log.warn("Localización de contenedor no encontrada con ID: {}", id);
        }
        return localizacion;
    }

    public ContenedorLocalizacion save(ContenedorLocalizacion contenedorLocalizacion) {
        log.info("Guardando nueva localización de contenedor");
        ContenedorLocalizacion saved = contenedorLocalizacionRepository.save(contenedorLocalizacion);
        log.debug("Localización guardada con ID: {}", saved.getId());
        return saved;
    }

    public ContenedorLocalizacion update(UUID id, ContenedorLocalizacion contenedorLocalizacionDetails) {
        log.info("Actualizando localización de contenedor con ID: {}", id);
        ContenedorLocalizacion contenedorLocalizacion = contenedorLocalizacionRepository.findById(id).orElse(null);
        if (contenedorLocalizacion != null) {
            contenedorLocalizacion.setContenedor(contenedorLocalizacionDetails.getContenedor());
            contenedorLocalizacion.setDescripcion(contenedorLocalizacionDetails.getDescripcion());
            contenedorLocalizacion.setLat(contenedorLocalizacionDetails.getLat());
            contenedorLocalizacion.setLng(contenedorLocalizacionDetails.getLng());
            contenedorLocalizacion.setFechaRegistro(contenedorLocalizacionDetails.getFechaRegistro());
            contenedorLocalizacion.setTipo(contenedorLocalizacionDetails.getTipo());
            contenedorLocalizacion.setReferenciaId(contenedorLocalizacionDetails.getReferenciaId());
            ContenedorLocalizacion updated = contenedorLocalizacionRepository.save(contenedorLocalizacion);
            log.info("Localización actualizada exitosamente con ID: {}", updated.getId());
            return updated;
        }
        log.warn("No se pudo actualizar la localización, ID no encontrado: {}", id);
        return null;
    }

    public ContenedorLocalizacion partialUpdate(UUID id, ContenedorLocalizacion contenedorLocalizacionDetails) {
        log.info("Actualizando parcialmente localización de contenedor con ID: {}", id);
        ContenedorLocalizacion contenedorLocalizacion = contenedorLocalizacionRepository.findById(id).orElse(null);
        if (contenedorLocalizacion != null) {
            if (contenedorLocalizacionDetails.getContenedor() != null) {
                contenedorLocalizacion.setContenedor(contenedorLocalizacionDetails.getContenedor());
            }
            if (contenedorLocalizacionDetails.getDescripcion() != null) {
                contenedorLocalizacion.setDescripcion(contenedorLocalizacionDetails.getDescripcion());
            }
            if (contenedorLocalizacionDetails.getLat() != null) {
                contenedorLocalizacion.setLat(contenedorLocalizacionDetails.getLat());
            }
            if (contenedorLocalizacionDetails.getLng() != null) {
                contenedorLocalizacion.setLng(contenedorLocalizacionDetails.getLng());
            }
            if (contenedorLocalizacionDetails.getFechaRegistro() != null) {
                contenedorLocalizacion.setFechaRegistro(contenedorLocalizacionDetails.getFechaRegistro());
            }
            if (contenedorLocalizacionDetails.getTipo() != null) {
                contenedorLocalizacion.setTipo(contenedorLocalizacionDetails.getTipo());
            }
            if (contenedorLocalizacionDetails.getReferenciaId() != null) {
                contenedorLocalizacion.setReferenciaId(contenedorLocalizacionDetails.getReferenciaId());
            }
            ContenedorLocalizacion updated = contenedorLocalizacionRepository.save(contenedorLocalizacion);
            log.info("Localización actualizada parcialmente con ID: {}", updated.getId());
            return updated;
        }
        log.warn("No se pudo actualizar la localización, ID no encontrado: {}", id);
        return null;
    }


    public void deleteById(UUID id) {
        log.info("Eliminando localización de contenedor con ID: {}", id);
        contenedorLocalizacionRepository.deleteById(id);
        log.debug("Localización eliminada con ID: {}", id);
    }


}
