package back.rutas.Services;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;

import back.rutas.Exceptions.IllegalTramoStateException;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.Ruta;
import back.rutas.Models.TipoTramo;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.TramoRepository;
import jakarta.persistence.EntityNotFoundException;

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

    public Tramo findById(@NonNull UUID id) throws EntityNotFoundException {
        return tramoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No se encontro tramo con ese id"));
    }

    public Tramo save(@NonNull Tramo tramo) {
        return tramoRepository.save(tramo);
    }

    public void deleteById(@NonNull UUID id) {
        tramoRepository.deleteById(id);
    }

    // no lo guarda porque los tramos cuando se crean se agregan a una ruta, y si no pasa la validacion se debe descartar sin persistir
    // lo guarda el rutaService luego de que pase las validaciones
    public Tramo createTramoNoSave(Ruta ruta, int orden, int tipoId, double latitudOrigen, double longitudOrigen,
            double latitudDestino, double longitudDestino, String descripcionOrigen, String descripcionDestino,
            UUID depositoOrigenId, UUID depositoDestinoId) throws IllegalStateException, EntityNotFoundException {
        TipoTramo tipo = tipoTramoService.findById(tipoId);
        try {
            EstadoTramo estado = estadoTramoService.findByNombre("PLANIFICADO");

            Tramo tramo = new Tramo(ruta, orden, tipo, estado, latitudOrigen, longitudOrigen, latitudDestino,
                    longitudDestino,
                    descripcionOrigen, descripcionDestino, depositoOrigenId, depositoDestinoId);
            return tramo;
        } catch (EntityNotFoundException e) {
            throw new IllegalStateException("No se encontro el estado 'PLANIFICADO' para el tramo");
        }
    }

    public Tramo updateTramoEstado(@NonNull UUID id, int estadoId) throws EntityNotFoundException {
        Tramo tramo = findById(id);
        if (tramo == null) {
            throw new EntityNotFoundException("No se encontro tramo con ese id");
        }
        EstadoTramo estado = estadoTramoService.findById(estadoId);
        tramo.setEstado(estado);
        return save(tramo);
    }

    public Tramo asignarCamionToTramo(@NonNull UUID id, @NonNull UUID camionId) throws EntityNotFoundException, IllegalStateException {
        Tramo tramo = findById(id);
        try {
            EstadoTramo asignado = estadoTramoService.findByNombre("ASIGNADO");
            tramo.asignarCamion(camionId, asignado);
            return save(tramo);
        }
        catch (EntityNotFoundException e) {
            throw new IllegalStateException("No se encontro el estado 'ASIGNADO' para el tramo");
        }
    }

    public Tramo iniciarTramo(@NonNull UUID id) throws EntityNotFoundException, IllegalStateException, IllegalTramoStateException {
        Tramo tramo = findById(id);
        try {
            EstadoTramo estado = estadoTramoService.findByNombre("EN_CURSO");
            tramo.iniciarTramo(new Date(), estado);
            return save(tramo);
        }
        catch (EntityNotFoundException e) {
            throw new IllegalStateException("No se encontro el estado 'EN_CURSO' para el tramo");
        }
    }

    public Tramo finalizarTramo(@NonNull UUID id) throws EntityNotFoundException, IllegalStateException, IllegalTramoStateException {
        Tramo tramo = findById(id);
        try {
            EstadoTramo estado = estadoTramoService.findByNombre("FINALIZADO");
            tramo.finalizarTramo(new Date(), estado);
            return save(tramo);
        }
        catch (EntityNotFoundException e) {
            throw new IllegalStateException("No se encontro el estado 'FINALIZADO' para el tramo");
        }
    }

    public void eliminarTramo(@NonNull UUID id) throws EntityNotFoundException, IllegalStateException {
        Tramo tramo = findById(id);
        tramo.getRuta().removeTramo(tramo);
        deleteById(id);
    }

    public void eliminarTramo(@NonNull UUID id) throws EntityNotFoundException, IllegalStateException {
        Tramo tramo = findById(id);
        tramo.getRuta().removeTramo(tramo);
        deleteById(id);
    }
}
