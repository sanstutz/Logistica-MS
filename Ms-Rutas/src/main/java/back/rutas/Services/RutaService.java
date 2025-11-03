package back.rutas.Services;

import back.rutas.Exceptions.DuplicateTramoException;
import back.rutas.Exceptions.InexistentEntityException;
import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Ruta;
import back.rutas.Models.Tramo;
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
    private EstadoRutaService estadoRutaService;

    @Autowired
    private TramoService tramoService;

    public List<Ruta> findAll() {
        return rutaRepository.findAll();
    }

    public Ruta findById(@NonNull UUID id) throws InexistentEntityException {
        return rutaRepository.findById(id).orElseThrow(() -> new InexistentEntityException("No existe ruta con ese id"));
    }

    public Ruta save(@NonNull Ruta ruta) {
        return rutaRepository.save(ruta);
    }

    public void deleteById(@NonNull UUID id) {
        rutaRepository.deleteById(id);
    }

    public Ruta createRuta(@NonNull UUID solicitudId, String direccionOrigen, String direccionDestino,
            double latitudOrigen, double longitudOrigen, double latitudDestino, double longitudDestino) throws IllegalStateException {
        try {
            EstadoRuta estadoEstimado = estadoRutaService.findByNombre("ESTIMADO");
            Ruta ruta = new Ruta(solicitudId, estadoEstimado, direccionOrigen, direccionDestino, latitudOrigen,
                    longitudOrigen, latitudDestino, longitudDestino);
            return save(ruta);
        }
        catch (InexistentEntityException e) {
            throw new IllegalStateException("No se encontro el estado 'ESTIMADO' para la ruta");
        }
    }

    public Ruta update(UUID id, UUID solicitudId, String direccionOrigen, String direccionDestino, double latitudOrigen,
            double longitudOrigen, double latitudDestino, double longitudDestino) throws InexistentEntityException {
        Ruta ruta = findById(id);

        ruta.setSolicitudId(solicitudId);
        ruta.setDireccionOrigen(direccionOrigen);
        ruta.setDireccionDestino(direccionDestino);
        ruta.setLatitudOrigen(latitudOrigen);
        ruta.setLongitudOrigen(longitudOrigen);
        ruta.setLatitudDestino(latitudDestino);
        ruta.setLongitudDestino(longitudDestino);
        return save(ruta);
    }

    // IMPORTANTE: usar las clases wrapper en vez de los primitivos para permitir null y evitar NullPointerException
    public Ruta updatePartial(UUID id, UUID solicitudId, String direccionOrigen, String direccionDestino, Double latitudOrigen,
            Double longitudOrigen, Double latitudDestino, Double longitudDestino) throws InexistentEntityException {
        Ruta ruta = findById(id);

        if (solicitudId != null)
            ruta.setSolicitudId(solicitudId);
        if (direccionOrigen != null)
            ruta.setDireccionOrigen(direccionOrigen);
        if (direccionDestino != null)
            ruta.setDireccionDestino(direccionDestino);
        if (latitudOrigen != null)
            ruta.setLatitudOrigen(latitudOrigen);
        if (longitudOrigen != null)
            ruta.setLongitudOrigen(longitudOrigen);
        if (latitudDestino != null)
            ruta.setLatitudDestino(latitudDestino);
        if (longitudDestino != null)
            ruta.setLongitudDestino(longitudDestino);
        return save(ruta);
    }

    public Ruta setEstado(UUID id, int estadoId) throws InexistentEntityException {
        Ruta ruta = findById(id);
        EstadoRuta estado = estadoRutaService.findById(estadoId);
        ruta.setEstado(estado);
        return save(ruta);
    }

    public Tramo addTramo(UUID id, int orden, int tipoId, double latitudOrigen, double longitudOrigen,
            double latitudDestino, double longitudDestino, String descripcionOrigen, String descripcionDestino,
            UUID depositoOrigenId, UUID depositoDestinoId) throws DuplicateTramoException, InexistentEntityException, IllegalStateException {
        Ruta ruta = findById(id);
        Tramo tramo = tramoService.createTramoNoSave(ruta, orden, tipoId, latitudOrigen, longitudOrigen,
                latitudDestino, longitudDestino, descripcionOrigen, descripcionDestino, depositoOrigenId, depositoDestinoId);

        ruta.addTramo(tramo);
        tramoService.save(tramo); // guardarlo despues de agregarlo para que pasen las validaciones
        return tramo;
    }

    public void removeTramo(UUID rutaId, UUID tramoId) throws InexistentEntityException {
        Ruta ruta = findById(rutaId);
        Tramo tramo = tramoService.findById(tramoId);
        ruta.removeTramo(tramo);
        tramoService.deleteById(tramoId);
    }
}
