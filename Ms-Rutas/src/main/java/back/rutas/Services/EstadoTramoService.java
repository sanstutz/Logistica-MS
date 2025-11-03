package back.rutas.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import back.rutas.Models.EstadoTramo;
import back.rutas.Repositories.EstadoTramoRepository;

@Service
public class EstadoTramoService {
    @Autowired
    private EstadoTramoRepository estadoTramoRepository;

    public EstadoTramo findById(int id) {
        return estadoTramoRepository.findById(id).orElseThrow(() -> new IllegalStateException("No existe un estado de tramo con ese id"));
    }

    public EstadoTramo findByNombre(@NonNull String nombre) {
        return estadoTramoRepository.findByNombreIgnoreCase(nombre).orElseThrow(() -> new IllegalStateException("No existe un estado de tramo con ese nombre"));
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
