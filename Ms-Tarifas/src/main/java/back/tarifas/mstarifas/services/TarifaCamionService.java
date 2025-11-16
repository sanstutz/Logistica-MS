package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.TarifaCamion;
import back.tarifas.mstarifas.repositories.TarifaCamionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class TarifaCamionService {

    private static final Logger log = LoggerFactory.getLogger(TarifaCamionService.class);

    @Autowired
    private TarifaCamionRepository repository;


    public List<TarifaCamion> findAll() {
        log.info("Buscando todas las tarifas de camión");
        List<TarifaCamion> tarifas = repository.findAll();
        log.info("Se encontraron {} tarifas de camión", tarifas.size());
        return tarifas;
    }

    public TarifaCamion findById(UUID id) {
        log.info("Buscando tarifa de camión con id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Tarifa de camión no encontrada con id: {}", id);
                    return new EntityNotFoundException("Tarifa de camión no encontrada");
                });
    }

    public TarifaCamion save(TarifaCamion tarifaCamion) {
        log.info("Guardando nueva tarifa de camión");
        TarifaCamion saved = repository.save(tarifaCamion);
        log.info("Tarifa de camión guardada exitosamente con id: {}", saved.getId());
        return saved;
    }

    public TarifaCamion update(UUID id, TarifaCamion datos) {
        log.info("Actualizando tarifa de camión con id: {}", id);
        TarifaCamion t = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Tarifa de camión no encontrada con id: {} para actualizar", id);
                    return new EntityNotFoundException("Tarifa de camión no encontrada para actualizar");
                });

        if (datos.getDescripcion() != null) t.setDescripcion(datos.getDescripcion());
        if (datos.getCostoBaseKm() != 0) t.setCostoBaseKm(datos.getCostoBaseKm());
        /*if (datos.getCapacidadVolumenMax() != 0) t.setCapacidadVolumenMax(datos.getCapacidadVolumenMax());
        if (datos.getCapacidadPesoMax() != 0) t.setCapacidadPesoMax(datos.getCapacidadPesoMax());*/
        if (datos.getFechaVigenciaDesde() != null) t.setFechaVigenciaDesde(datos.getFechaVigenciaDesde());
        if (datos.getFechaVigenciaHasta() != null) t.setFechaVigenciaHasta(datos.getFechaVigenciaHasta());

        TarifaCamion updated = repository.save(t);
        log.info("Tarifa de camión actualizada exitosamente con id: {}", id);
        return updated;
    }

    public void deleteById(UUID id) {
        log.info("Eliminando tarifa de camión con id: {}", id);
        repository.deleteById(id);
        log.info("Tarifa de camión eliminada exitosamente con id: {}", id);
    }

    public TarifaCamion getVigenteById(UUID camionId) {
        log.info("Buscando tarifa vigente para camión con id: {}", camionId);
        return repository.findVigentePorCamion(camionId, LocalDate.now())
                .orElseThrow(() -> {
                    log.error("Tarifa de camión vigente no encontrada para camión: {}", camionId);
                    return new EntityNotFoundException("Tarifa de camión vigente no encontrada");
                });
    }

    public double getCostoPorKm(UUID camionId, double volumenContenedorM3, double pesoContenedorKg) {
        log.info("Obteniendo costo por km para camión: {}, volumen: {}, peso: {}", camionId, volumenContenedorM3, pesoContenedorKg);
        TarifaCamion tarifa = getVigenteById(camionId);
        double costo = tarifa.getCostoBaseKm();
        log.info("Costo por km obtenido: {}", costo);
        return costo;
    }
}
