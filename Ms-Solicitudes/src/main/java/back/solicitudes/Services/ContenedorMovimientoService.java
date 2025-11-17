package back.solicitudes.Services;

import back.solicitudes.Models.ContenedorMovimiento;
import back.solicitudes.Repositories.ContenedorMovimientoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorMovimientoService {

    private static final Logger log = LoggerFactory.getLogger(ContenedorMovimientoService.class);

    @Autowired
    private ContenedorMovimientoRepository contenedorMovimientoRepository;

    public List<ContenedorMovimiento> findAll() {
        log.info("Obteniendo lista de todos los movimientos de contenedores");
        List<ContenedorMovimiento> movimientos = contenedorMovimientoRepository.findAll();
        log.debug("Se encontraron {} movimientos", movimientos.size());
        return movimientos;
    }

    public ContenedorMovimiento findById(UUID id) {
        log.info("Buscando movimiento de contenedor con ID: {}", id);
        ContenedorMovimiento movimiento = contenedorMovimientoRepository.findById(id).orElse(null);
        if (movimiento == null) {
            log.warn("Movimiento de contenedor no encontrado con ID: {}", id);
        }
        return movimiento;
    }

    public ContenedorMovimiento save(ContenedorMovimiento contenedorMovimiento) {
        log.info("Guardando nuevo movimiento de contenedor");
        ContenedorMovimiento saved = contenedorMovimientoRepository.save(contenedorMovimiento);
        log.debug("Movimiento guardado con ID: {}", saved.getId());
        return saved;
    }

    public ContenedorMovimiento update(UUID id, ContenedorMovimiento contenedorMovimientoDetails) {
        log.info("Actualizando movimiento de contenedor con ID: {}", id);
        ContenedorMovimiento contenedorMovimiento = contenedorMovimientoRepository.findById(id).orElse(null);
        if (contenedorMovimiento != null) {
            contenedorMovimiento.setContenedor(contenedorMovimientoDetails.getContenedor());
            contenedorMovimiento.setReferenciaId(contenedorMovimientoDetails.getReferenciaId());
            contenedorMovimiento.setOrigenLat(contenedorMovimientoDetails.getOrigenLat());
            contenedorMovimiento.setOrigenLng(contenedorMovimientoDetails.getOrigenLng());
            contenedorMovimiento.setDestinoLat(contenedorMovimientoDetails.getDestinoLat());
            contenedorMovimiento.setDestinoLng(contenedorMovimientoDetails.getDestinoLng());
            contenedorMovimiento.setTipo(contenedorMovimientoDetails.getTipo());
            contenedorMovimiento.setFecha(contenedorMovimientoDetails.getFecha());
            ContenedorMovimiento updated = contenedorMovimientoRepository.save(contenedorMovimiento);
            log.info("Movimiento actualizado exitosamente con ID: {}", updated.getId());
            return updated;
        }
        log.warn("No se pudo actualizar el movimiento, ID no encontrado: {}", id);
        return null;
    }

    public ContenedorMovimiento partialUpdate(UUID id, ContenedorMovimiento contenedorMovimientoDetails) {
        log.info("Actualizando parcialmente movimiento de contenedor con ID: {}", id);
        ContenedorMovimiento contenedorMovimiento = contenedorMovimientoRepository.findById(id).orElse(null);
        if (contenedorMovimiento != null) {
            if (contenedorMovimientoDetails.getContenedor() != null) {
                contenedorMovimiento.setContenedor(contenedorMovimientoDetails.getContenedor());
            }
            if (contenedorMovimientoDetails.getReferenciaId() != null) {
                contenedorMovimiento.setReferenciaId(contenedorMovimientoDetails.getReferenciaId());
            }
            if (contenedorMovimientoDetails.getOrigenLat() != null) {
                contenedorMovimiento.setOrigenLat(contenedorMovimientoDetails.getOrigenLat());
            }
            if (contenedorMovimientoDetails.getOrigenLng() != null) {
                contenedorMovimiento.setOrigenLng(contenedorMovimientoDetails.getOrigenLng());
            }
            if (contenedorMovimientoDetails.getDestinoLat() != null) {
                contenedorMovimiento.setDestinoLat(contenedorMovimientoDetails.getDestinoLat());
            }
            if (contenedorMovimientoDetails.getDestinoLng() != null) {
                contenedorMovimiento.setDestinoLng(contenedorMovimientoDetails.getDestinoLng());
            }
            if (contenedorMovimientoDetails.getTipo() != null) {
                contenedorMovimiento.setTipo(contenedorMovimientoDetails.getTipo());
            }
            if (contenedorMovimientoDetails.getFecha() != null) {
                contenedorMovimiento.setFecha(contenedorMovimientoDetails.getFecha());
            }
            ContenedorMovimiento updated = contenedorMovimientoRepository.save(contenedorMovimiento);
            log.info("Movimiento actualizado parcialmente con ID: {}", updated.getId());
            return updated;
        }
        log.warn("No se pudo actualizar el movimiento, ID no encontrado: {}", id);
        return null;
    }

    public void deleteById(UUID id) {
        log.info("Eliminando movimiento de contenedor con ID: {}", id);
        contenedorMovimientoRepository.deleteById(id);
        log.debug("Movimiento eliminado con ID: {}", id);
    }
}
