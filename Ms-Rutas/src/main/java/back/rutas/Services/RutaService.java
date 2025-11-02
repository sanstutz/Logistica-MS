package back.rutas.Services;

import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Ruta;
import back.rutas.Repositories.EstadoRutaRepository;
import back.rutas.Repositories.RutaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RutaService {
    @Autowired
    private RutaRepository rutaRepository;

    @Autowired
    private EstadoRutaRepository estadoRutaRepository;

    public List<Ruta> findAll() {
        return rutaRepository.findAll();
    }

    public Ruta findById(@NonNull UUID id) {
        return rutaRepository.findById(id).orElse(null);
    }

    public Ruta save(@NonNull Ruta ruta) {
        return rutaRepository.save(ruta);
    }

    public void deleteById(@NonNull UUID id) {
        rutaRepository.deleteById(id);
    }
    
    public EstadoRuta findEstadoRutaByNombre(@NonNull String nombre) {
        return estadoRutaRepository.findByNombre(nombre).orElse(null);
    }

    public EstadoRuta saveEstadoRuta(@NonNull EstadoRuta estado) {
        return estadoRutaRepository.save(estado);
    }

    public void deleteEstadoRutaById(int id) {
        estadoRutaRepository.deleteById(id);
    }
}
