package back.rutas.Services;

import back.rutas.Events.TramoFinalizadoEvent;
import back.rutas.Events.TramoIniciadoEvent;
import back.rutas.Exceptions.DuplicateTramoException;
import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Ruta;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.RutaRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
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

    public Ruta findById(@NonNull UUID id) throws EntityNotFoundException {
        return rutaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No existe ruta con ese id"));
    }

    public Ruta save(@NonNull Ruta ruta) {
        return rutaRepository.save(ruta);
    }

    public void deleteById(@NonNull UUID id) {
        rutaRepository.deleteById(id);
    }

    public Ruta createRuta(@NonNull UUID solicitudId, String direccionOrigen, String direccionDestino,
            double latitudOrigen, double longitudOrigen, double latitudDestino, double longitudDestino)
            throws IllegalStateException {
        try {
            EstadoRuta estadoEstimado = estadoRutaService.findByNombre("PLANIFICADA");
            Ruta ruta = new Ruta(solicitudId, estadoEstimado, direccionOrigen, direccionDestino, latitudOrigen,
                    longitudOrigen, latitudDestino, longitudDestino);
            return save(ruta);
        }
        catch (EntityNotFoundException e) {
            throw new IllegalStateException("No se encontro el estado 'PLANIFICADA' para la ruta");
        }
    }

    public Ruta update(@NonNull UUID id, UUID solicitudId, String direccionOrigen, String direccionDestino, double latitudOrigen,
            double longitudOrigen, double latitudDestino, double longitudDestino) throws EntityNotFoundException {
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
    public Ruta updatePartial(@NonNull UUID id, UUID solicitudId, String direccionOrigen, String direccionDestino, Double latitudOrigen,
            Double longitudOrigen, Double latitudDestino, Double longitudDestino) throws EntityNotFoundException {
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

    public Ruta setEstado(@NonNull UUID id, int estadoId) throws EntityNotFoundException {
        Ruta ruta = findById(id);
        EstadoRuta estado = estadoRutaService.findById(estadoId);
        ruta.setEstado(estado);
        return save(ruta);
    }

    public Tramo addTramo(@NonNull UUID id, int orden, int tipoId, double latitudOrigen, double longitudOrigen,
            double latitudDestino, double longitudDestino, String descripcionOrigen, String descripcionDestino,
            UUID depositoOrigenId, UUID depositoDestinoId)
            throws DuplicateTramoException, EntityNotFoundException, IllegalStateException {
        Ruta ruta = findById(id);
        Tramo tramo = tramoService.createTramoNoSave(ruta, orden, tipoId, latitudOrigen, longitudOrigen,
                latitudDestino, longitudDestino, descripcionOrigen, descripcionDestino, depositoOrigenId,
                depositoDestinoId);

        ruta.addTramo(tramo);
        tramoService.save(tramo); // guardarlo despues de agregarlo para que pasen las validaciones
        return tramo;
    }

    @EventListener
    public void onTramoIniciado(TramoIniciadoEvent event) {
        Tramo tramo = event.getTramo();
        Ruta ruta = tramo.getRuta();
        if (ruta.esPrimerTramo(tramo)) {
            try {
                EstadoRuta enCurso = estadoRutaService.findByNombre("EN_CURSO");
                ruta.setEstado(enCurso);
                save(ruta);
            } catch (EntityNotFoundException e) {
                // loguear el error
                System.err.println("No se encontro el estado 'EN_CURSO' para la ruta");
            }
        }
    }

    @EventListener
    public void onTramoFinalizado(TramoFinalizadoEvent event) {
        Tramo tramo = event.getTramo();
        Ruta ruta = tramo.getRuta();
        if (ruta.esUltimoTramo(tramo)) {
            try {
                EstadoRuta finalizado = estadoRutaService.findByNombre("FINALIZADA");
                ruta.finalizarRuta(finalizado);
                save(ruta);
            } catch (EntityNotFoundException e) {
                // loguear el error
                System.err.println("No se encontro el estado 'FINALIZADA' para la ruta");
            }
        }
    }

    public void removeTramo(UUID rutaId, UUID tramoId) throws EntityNotFoundException {
        Ruta ruta = findById(rutaId);
        Tramo tramo = tramoService.findById(tramoId);
        ruta.removeTramo(tramo);
        tramoService.deleteById(tramoId);
    }
}
