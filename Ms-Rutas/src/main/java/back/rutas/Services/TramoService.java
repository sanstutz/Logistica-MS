package back.rutas.Services;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import back.rutas.Exceptions.InexistentEntityException;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.Ruta;
import back.rutas.Models.TipoTramo;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.TramoRepository;

@Service
public class TramoService {
    @Autowired
    private TramoRepository tramoRepository;

    @Autowired
    private TipoTramoService tipoTramoService;

    @Autowired
    private EstadoTramoService estadoTramoService;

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

    public Tramo createTramoNoSave(Ruta ruta, int orden, int tipoId, double latitudOrigen, double longitudOrigen,
            double latitudDestino, double longitudDestino, String descripcionOrigen, String descripcionDestino,
            UUID depositoOrigenId, UUID depositoDestinoId) throws IllegalStateException, InexistentEntityException {
        TipoTramo tipo = tipoTramoService.findById(tipoId);
        try {
            EstadoTramo estado = estadoTramoService.findByNombre("ESTIMADO");

            Tramo tramo = new Tramo(ruta, orden, tipo, estado, latitudOrigen, longitudOrigen, latitudDestino,
                    longitudDestino,
                    descripcionOrigen, descripcionDestino, depositoOrigenId, depositoDestinoId);
            return tramo;
        } catch (InexistentEntityException e) {
            throw new IllegalStateException("No se encontro el estado 'ESTIMADO' para el tramo");
        }
    }
}
