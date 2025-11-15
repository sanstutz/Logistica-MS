package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.TarifaCamion;
import back.tarifas.mstarifas.repositories.TarifaCamionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class TarifaCamionService {

    @Autowired
    private TarifaCamionRepository repository;


    public List<TarifaCamion> findAll() {
        return repository.findAll();
    }

    public TarifaCamion findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarifa de camión no encontrada"));
    }

    public TarifaCamion save(TarifaCamion tarifaCamion) {
        return repository.save(tarifaCamion);
    }

    public TarifaCamion update(UUID id, TarifaCamion datos) {
        TarifaCamion t = findById(id);
        if (datos.getDescripcion() != null) t.setDescripcion(datos.getDescripcion());
        if (datos.getCostoBaseKm() != 0) t.setCostoBaseKm(datos.getCostoBaseKm());
        if (datos.getMultiplicadorCapacidad() != 0) t.setMultiplicadorCapacidad(datos.getMultiplicadorCapacidad());
        if (datos.getCapacidadVolumenMax() != 0) t.setCapacidadVolumenMax(datos.getCapacidadVolumenMax());
        if (datos.getCapacidadPesoMax() != 0) t.setCapacidadPesoMax(datos.getCapacidadPesoMax());
        if (datos.getFechaVigenciaDesde() != null) t.setFechaVigenciaDesde(datos.getFechaVigenciaDesde());
        if (datos.getFechaVigenciaHasta() != null) t.setFechaVigenciaHasta(datos.getFechaVigenciaHasta());
        return repository.save(t);
    }

    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    public TarifaCamion getVigenteById(UUID camionId) {
        return repository.findVigentePorCamion(camionId, LocalDate.now())
                .orElseThrow(() -> new EntityNotFoundException("Tarifa de camión vigente no encontrada"));
    }

    public List<TarifaCamion> getCamionesAptos(double volumenContenedorM3, double pesoContenedorKg) {
        List<TarifaCamion> tarifasVigentes = repository.findAllVigentes(LocalDate.now());

        return tarifasVigentes.stream()
                .filter(t -> t.getCapacidadVolumenMax() >= volumenContenedorM3
                        && t.getCapacidadPesoMax() >= pesoContenedorKg)
                .toList();
    }

    public TarifaCamion getCamionMasEconomico(double volumenContenedorM3, double pesoContenedorKg) {
        List<TarifaCamion> aptos = getCamionesAptos(volumenContenedorM3, pesoContenedorKg);

        return aptos.stream()
                .min(Comparator.comparingDouble(this::getCostoPorKmTarifa))
                .orElseThrow(() -> new EntityNotFoundException("No hay camiones aptos para este contenedor"));
    }

    private double getCostoPorKmTarifa(TarifaCamion tarifa) {
        return tarifa.getCostoBaseKm() * tarifa.getMultiplicadorCapacidad();
    }

    public double getCostoPorKmAproximado(double volumenContenedorM3, double pesoContenedorKg) {
        TarifaCamion camion = getCamionMasEconomico(volumenContenedorM3, pesoContenedorKg);
        return getCostoPorKmTarifa(camion);
    }
}
