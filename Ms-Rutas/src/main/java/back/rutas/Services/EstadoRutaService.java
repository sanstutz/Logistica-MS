package back.rutas.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import back.rutas.Models.EstadoRuta;
import back.rutas.Repositories.EstadoRutaRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class EstadoRutaService {
    
    private final EstadoRutaRepository estadoRutaRepository;

    @Autowired
    public EstadoRutaService(EstadoRutaRepository estadoRutaRepository) {
        this.estadoRutaRepository = estadoRutaRepository;
        inicializarEstadosDeRuta();
    }

    void inicializarEstadosDeRuta() {
        String[] estados = { "PLANIFICADA", "ASIGNADA", "EN_CURSO", "FINALIZADA" };
        for (String estado : estados) {
            if (estadoRutaRepository.findByNombreIgnoreCase(estado).isEmpty()) {
                EstadoRuta nuevoEstado = new EstadoRuta();
                nuevoEstado.setNombre(estado);
                estadoRutaRepository.save(nuevoEstado);
            }
        }
    }

    public EstadoRuta findById(int id) throws EntityNotFoundException {
        return estadoRutaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No existe un estado de ruta con ese id"));
    }

    public EstadoRuta findByNombre(@NonNull String nombre) throws EntityNotFoundException {
        return estadoRutaRepository.findByNombreIgnoreCase(nombre).orElseThrow(() -> new EntityNotFoundException("No existe un estado de ruta con ese nombre"));
    }

    public List<EstadoRuta> findAll() {
        return estadoRutaRepository.findAll();
    }

    public EstadoRuta save(@NonNull EstadoRuta estado) {
        return estadoRutaRepository.save(estado);
    }

    public void deleteById(int id) {
        estadoRutaRepository.deleteById(id);
    }
}
