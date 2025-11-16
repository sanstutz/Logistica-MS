package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.TarifaDeposito;
import back.tarifas.mstarifas.repositories.TarifaDepositoRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TarifaDepositoService {

    private static final Logger log = LoggerFactory.getLogger(TarifaDepositoService.class);

    @Autowired
    private TarifaDepositoRepository repository;


    public List<TarifaDeposito> findAll() {
        log.info("Buscando todas las tarifas de depósito");
        List<TarifaDeposito> tarifas = repository.findAll();
        log.info("Se encontraron {} tarifas de depósito", tarifas.size());
        return tarifas;
    }

    public TarifaDeposito findById(UUID id) {
        log.info("Buscando tarifa de depósito con id: {}", id);
        TarifaDeposito tarifa = repository.findById(id).orElse(null);
        if (tarifa != null) {
            log.info("Tarifa de depósito encontrada con id: {}", id);
        } else {
            log.warn("Tarifa de depósito no encontrada con id: {}", id);
        }
        return tarifa;
    }

    public TarifaDeposito save(TarifaDeposito tarifa) {
        log.info("Guardando nueva tarifa de depósito para depósito: {}", tarifa.getDepositoId());
        TarifaDeposito saved = repository.save(tarifa);
        log.info("Tarifa de depósito guardada exitosamente con id: {}", saved.getId());
        return saved;
    }

    public TarifaDeposito update(UUID id, TarifaDeposito datos) {
        log.info("Actualizando tarifa de depósito con id: {}", id);
        return repository.findById(id).map(t -> {
            if (datos.getDepositoId() != null)
                t.setDepositoId(datos.getDepositoId());
            if (datos.getCostoEstadiaDiaria() != null)
                t.setCostoEstadiaDiaria(datos.getCostoEstadiaDiaria());
            if (datos.getFechaVigenciaDesde() != null)
                t.setFechaVigenciaDesde(datos.getFechaVigenciaDesde());
            if (datos.getFechaVigenciaHasta() != null)
                t.setFechaVigenciaHasta(datos.getFechaVigenciaHasta());
            TarifaDeposito updated = repository.save(t);
            log.info("Tarifa de depósito actualizada exitosamente con id: {}", id);
            return updated;
        }).orElseThrow(() -> {
            log.error("Tarifa de depósito no encontrada con id: {} para actualizar", id);
            return new EntityNotFoundException("Tarifa de depósito no encontrada para actualizar");
        });
    }

    public void delete(UUID id) {
        log.info("Eliminando tarifa de depósito con id: {}", id);
        repository.deleteById(id);
        log.info("Tarifa de depósito eliminada exitosamente con id: {}", id);
    }

    public void deleteAll() {
        log.warn("Eliminando todas las tarifas de depósito");
        repository.deleteAll();
        log.warn("Todas las tarifas de depósito han sido eliminadas");
    }

    public TarifaDeposito findVigenteById(UUID depositoId) {
        log.info("Buscando tarifa vigente para depósito: {}", depositoId);
        Optional<TarifaDeposito> tarifaOpt = repository.findVigentePorDeposito(depositoId, LocalDate.now());
        return tarifaOpt.orElseThrow(() -> {
            log.error("No hay tarifa vigente para el depósito con ID: {}", depositoId);
            return new EntityNotFoundException("No hay tarifa vigente para el depósito con ID: " + depositoId);
        });
    }

    public double getCostoEstadiaDiaria(UUID depositoId) {
        log.info("Obteniendo costo de estadía diaria para depósito: {}", depositoId);
        TarifaDeposito tarifa = findVigenteById(depositoId);

        LocalDate hoy = LocalDate.now();
        if (tarifa.getFechaVigenciaDesde() != null && hoy.isBefore(tarifa.getFechaVigenciaDesde())) {
            log.error("La tarifa aún no está vigente para depósito: {}", depositoId);
            throw new EntityNotFoundException("La tarifa aún no está vigente");
        }
        if (tarifa.getFechaVigenciaHasta() != null && hoy.isAfter(tarifa.getFechaVigenciaHasta())) {
            log.error("La tarifa está vencida para depósito: {}", depositoId);
            throw new EntityNotFoundException("La tarifa está vencida");
        }

        double costo = tarifa.getCostoEstadiaDiaria();
        log.info("Costo de estadía diaria obtenido: {} para depósito: {}", costo, depositoId);
        return costo;
    }

    public double getTarifaPromedioDeposito() {
        log.info("Obteniendo tarifa promedio de depósito");
        List<TarifaDeposito> tarifasVigentes = repository.findAllVigentes(LocalDate.now());

        if (tarifasVigentes.isEmpty()) {
            log.error("No existen tarifas vigentes de depósitos");
            throw new EntityNotFoundException("No existen tarifas vigentes de depósitos");
        }

        double suma = tarifasVigentes.stream()
                .mapToDouble(TarifaDeposito::getCostoEstadiaDiaria)
                .sum();

        double promedio = Math.round((suma / tarifasVigentes.size()) * 100.0) / 100.0;
        log.info("Tarifa promedio de depósito calculada: {} (basada en {} tarifas)", promedio, tarifasVigentes.size());
        return promedio;
    }
}