package back.rutas.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import back.rutas.Models.EstadoTramo;
import back.rutas.Repositories.EstadoTramoRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class EstadoTramoService {
    private final EstadoTramoRepository estadoTramoRepository;

    @Autowired
    public EstadoTramoService(EstadoTramoRepository estadoTramoRepository) {
        this.estadoTramoRepository = estadoTramoRepository;
        inicializarEstadosDeTramo();
    }

    void inicializarEstadosDeTramo() {
        String[] estados = { "PLANIFICADO", "ASIGNADO", "EN_CURSO", "FINALIZADO" };
        for (String estado : estados) {
            if (estadoTramoRepository.findByNombreIgnoreCase(estado).isEmpty()) {
                EstadoTramo nuevoEstado = new EstadoTramo();
                nuevoEstado.setNombre(estado);
                estadoTramoRepository.save(nuevoEstado);
            }
        }
    }

    public EstadoTramo findById(int id) throws EntityNotFoundException {
        return estadoTramoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No existe un estado de tramo con ese id"));
    }

    public EstadoTramo findByNombre(@NonNull String nombre) throws EntityNotFoundException {
        return estadoTramoRepository.findByNombreIgnoreCase(nombre).orElseThrow(() -> new EntityNotFoundException("No existe un estado de tramo con ese nombre"));
    }

    public List<EstadoTramo> findAll() {
        return estadoTramoRepository.findAll();
    }

    public EstadoTramo save(@NonNull EstadoTramo estado) {
        return estadoTramoRepository.save(estado);
    }

    public void deleteById(int id) {
        estadoTramoRepository.deleteById(id);
    }
}
