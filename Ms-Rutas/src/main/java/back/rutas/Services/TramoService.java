package back.rutas.Services;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import back.rutas.Models.EstadoTramo;
import back.rutas.Models.TipoTramo;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.EstadoTramoRepository;
import back.rutas.Repositories.TipoTramoRepository;
import back.rutas.Repositories.TramoRepository;

@Service
public class TramoService {
    @Autowired
    private TramoRepository tramoRepository;

    @Autowired
    private EstadoTramoRepository estadoTramoRepository;

    @Autowired
    private TipoTramoRepository tipoTramoRepository;

    public List<Tramo> findAll() {
        return tramoRepository.findAll();
    }

    public Tramo findById(@NonNull UUID id) {
        return tramoRepository.findById(id).orElse(null);
    }

    public Tramo save(@NonNull Tramo tramo) {
        return tramoRepository.save(tramo);
    }

    public void deleteById(@NonNull UUID id) {
        tramoRepository.deleteById(id);
    }

    public EstadoTramo findEstadoTramoByNombre(@NonNull String nombre) {
        return estadoTramoRepository.findByNombre(nombre).orElse(null);
    }

    public EstadoTramo savEstadoTramo(@NonNull EstadoTramo estado) {
        return estadoTramoRepository.save(estado);
    }

    public void deleteEstadoTramoById(int id) {
        estadoTramoRepository.deleteById(id);
    }

    public TipoTramo findTipoTramoByNombre(@NonNull String nombre) {
        return tipoTramoRepository.findByNombre(nombre).orElse(null);
    }

    public TipoTramo saveTipoTramo(@NonNull TipoTramo tipoTramo) {
        return tipoTramoRepository.save(tipoTramo);
    }

    public void deleteTipoTramoById(int id) {
        tipoTramoRepository.deleteById(id);
    }
}
