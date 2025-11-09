package back.rutas.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;


import back.rutas.Models.TipoTramo;
import back.rutas.Repositories.TipoTramoRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class TipoTramoService {
    private final TipoTramoRepository tipoTramoRepository;

    @Autowired
    public TipoTramoService(TipoTramoRepository tipoTramoRepository) {
        this.tipoTramoRepository = tipoTramoRepository;
        inicializarTiposDeTramo();
    }

    void inicializarTiposDeTramo() {
        String[] tipos = { "ORIGEN-DEPOSITO", "DEPOSITO-DEPOSITO", "DEPOSITO-DESTINO", "ORIGEN-DESTINO" };
        for (String tipo : tipos) {
            if (tipoTramoRepository.findByNombreIgnoreCase(tipo).isEmpty()) {
                TipoTramo nuevoTipo = new TipoTramo();
                nuevoTipo.setNombre(tipo);
                tipoTramoRepository.save(nuevoTipo);
            }
        }
    }

    public TipoTramo findById(int id) throws EntityNotFoundException {
        return tipoTramoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No existe un tipo de tramo con ese id"));
    }

    public TipoTramo findByNombre(@NonNull String nombre) throws EntityNotFoundException {
        return tipoTramoRepository.findByNombreIgnoreCase(nombre).orElseThrow(() -> new EntityNotFoundException("No existe un tipo de tramo con ese nombre"));
    }

    public List<TipoTramo> findAll() {
        return tipoTramoRepository.findAll();
    }

    public TipoTramo save(@NonNull TipoTramo tipoTramo) {
        return tipoTramoRepository.save(tipoTramo);
    }

    public void deleteById(int id) {
        tipoTramoRepository.deleteById(id);
    }
}
