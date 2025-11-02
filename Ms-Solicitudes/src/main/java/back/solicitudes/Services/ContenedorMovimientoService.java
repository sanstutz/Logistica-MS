package back.solicitudes.Services;

import back.solicitudes.Models.ContenedorMovimiento;
import back.solicitudes.Repositories.ContenedorMovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorMovimientoService {
    @Autowired
    private ContenedorMovimientoRepository contenedorMovimientoRepository;

    public List<ContenedorMovimiento> findAll() {
        return contenedorMovimientoRepository.findAll();
    }

    public ContenedorMovimiento findById(UUID id) {
        return contenedorMovimientoRepository.findById(id).orElse(null);
    }

    public ContenedorMovimiento save(ContenedorMovimiento contenedorMovimiento) {
        return contenedorMovimientoRepository.save(contenedorMovimiento);
    }

    public ContenedorMovimiento update(UUID id, ContenedorMovimiento contenedorMovimientoDetails) {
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
            return contenedorMovimientoRepository.save(contenedorMovimiento);
        }
        return null;
    }

    public ContenedorMovimiento partialUpdate(UUID id, ContenedorMovimiento contenedorMovimientoDetails) {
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
            return contenedorMovimientoRepository.save(contenedorMovimiento);
        }
        return null;
    }

    public void deleteById(UUID id) {
        contenedorMovimientoRepository.deleteById(id);
    }
}
