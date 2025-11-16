package back.tarifas.mstarifas.services;
import back.tarifas.mstarifas.models.TarifaContenedor;
import back.tarifas.mstarifas.repositories.TarifaContenedorRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TarifaContenedorService {

    private static final Logger log = LoggerFactory.getLogger(TarifaContenedorService.class);

    @Autowired
    private TarifaContenedorRepository repository;

    /* =====================================================
     * CRUD BÁSICO
     * ===================================================== */
    public List<TarifaContenedor> findAll() {
        log.info("Buscando todas las tarifas de contenedor");
        List<TarifaContenedor> tarifas = repository.findAll();
        log.info("Se encontraron {} tarifas de contenedor", tarifas.size());
        return tarifas;
    }

    public TarifaContenedor findById(UUID id) {
        log.info("Buscando tarifa de contenedor con id: {}", id);
        TarifaContenedor tarifa = repository.findById(id).orElse(null);
        if (tarifa != null) {
            log.info("Tarifa de contenedor encontrada con id: {}", id);
        } else {
            log.warn("Tarifa de contenedor no encontrada con id: {}", id);
        }
        return tarifa;
    }

    public TarifaContenedor save(TarifaContenedor tarifa) {
        log.info("Guardando nueva tarifa de contenedor");
        TarifaContenedor saved = repository.save(tarifa);
        log.info("Tarifa de contenedor guardada exitosamente con id: {}", saved.getId());
        return saved;
    }

    public TarifaContenedor update(UUID id, TarifaContenedor datos) {
        log.info("Actualizando tarifa de contenedor con id: {}", id);
        return repository.findById(id).map(t -> {

            if (datos.getDescripcion() != null)
                t.setDescripcion(datos.getDescripcion());

            // ✅ Corrige campos: primero volumen, luego peso
            if (datos.getRangoVolumenMin() != null)
                t.setRangoVolumenMin(datos.getRangoVolumenMin());
            if (datos.getRangoVolumenMax() != null)
                t.setRangoVolumenMax(datos.getRangoVolumenMax());

            if (datos.getRangoPesoMin() != null)
                t.setRangoPesoMin(datos.getRangoPesoMin());
            if (datos.getRangoPesoMax() != null)
                t.setRangoPesoMax(datos.getRangoPesoMax());

            if (datos.getCostoKmBase() != null)
                t.setCostoKmBase(datos.getCostoKmBase());

            if (datos.getVigenteDesde() != null)
                t.setVigenteDesde(datos.getVigenteDesde());
            if (datos.getVigenteHasta() != null)
                t.setVigenteHasta(datos.getVigenteHasta());

            TarifaContenedor updated = repository.save(t);
            log.info("Tarifa de contenedor actualizada exitosamente con id: {}", id);
            return updated;
        }).orElseThrow(() -> {
            log.error("Tarifa de contenedor no encontrada con id: {} para actualizar", id);
            return new EntityNotFoundException("Tarifa de contenedor no encontrada para actualizar");
        });
    }

    public void delete(UUID id) {
        log.info("Eliminando tarifa de contenedor con id: {}", id);
        repository.deleteById(id);
        log.info("Tarifa de contenedor eliminada exitosamente con id: {}", id);
    }


    /* =====================================================
     * LÓGICA DE NEGOCIO
     * ===================================================== */

    /**
     * Busca la tarifa vigente según volumen y peso del contenedor.
     * Debe coincidir dentro de los rangos configurados y estar vigente hoy.
     */
    public TarifaContenedor getTarifaVigente(double volumen, double peso) {
        log.info("Buscando tarifa vigente para volumen: {} y peso: {}", volumen, peso);
        Optional<TarifaContenedor> tarifaOpt =
                repository.findVigenteFor(volumen, peso, LocalDate.now());

        return tarifaOpt.orElseThrow(() -> {
            log.error("No existe tarifa vigente para volumen: {} y peso: {}", volumen, peso);
            return new EntityNotFoundException("No existe tarifa vigente para ese rango de peso/volumen");
        });
    }

    /**
     * Devuelve el costo base por km según la tarifa vigente.
     */
    public double getCostoPorKmBase(double volumen, double peso) {
        log.info("Obteniendo costo por km base para volumen: {} y peso: {}", volumen, peso);
        TarifaContenedor tarifa = getTarifaVigente(volumen, peso);

        // Validación adicional de vigencia
        LocalDate hoy = LocalDate.now();
        if (tarifa.getVigenteDesde() != null && hoy.isBefore(tarifa.getVigenteDesde())) {
            log.error("Tarifa aún no vigente, fecha desde: {}", tarifa.getVigenteDesde());
            throw new EntityNotFoundException("Tarifa aún no vigente");
        }
        if (tarifa.getVigenteHasta() != null && hoy.isAfter(tarifa.getVigenteHasta())) {
            log.error("Tarifa vencida, fecha hasta: {}", tarifa.getVigenteHasta());
            throw new EntityNotFoundException("Tarifa vencida");
        }

        double costo = tarifa.getCostoKmBase();
        log.info("Costo por km base obtenido: {}", costo);
        return costo;
    }
}