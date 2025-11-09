package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.TarifaCamion;
import back.tarifas.mstarifas.repositories.TarifaCamionRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TarifaCamionService {
    @Autowired
    private TarifaCamionRepository tarifaCamionRepository;

    public TarifaCamion findById(UUID id) {

        return tarifaCamionRepository.findById(id).orElse(null);
    }
    public List<TarifaCamion> findAll() {

        return tarifaCamionRepository.findAll();
    }

    public TarifaCamion save(TarifaCamion tarifaCamion) {

        return tarifaCamionRepository.save(tarifaCamion);
    }

    public TarifaCamion update(UUID id, TarifaCamion tarifaCamion) {
        TarifaCamion existingTarifaCamion = tarifaCamionRepository.findById(id).orElse(null);
        if (existingTarifaCamion == null) {
            return null;
        }
        if (tarifaCamion.getDescripcion() != null) {
            existingTarifaCamion.setDescripcion(tarifaCamion.getDescripcion());
        }
        if (tarifaCamion.getMultiplicadorCapacidad() != null) {
            existingTarifaCamion.setMultiplicadorCapacidad(tarifaCamion.getMultiplicadorCapacidad());
        }

        if (tarifaCamion.getFechaVigenciaDesde() != null) {
            existingTarifaCamion.setFechaVigenciaDesde(tarifaCamion.getFechaVigenciaDesde());
        }
        if (tarifaCamion.getFechaVigenciaHasta() != null) {
            existingTarifaCamion.setFechaVigenciaHasta(tarifaCamion.getFechaVigenciaHasta());
        }

        if( tarifaCamion.getCostoBaseKm() != null) {
            existingTarifaCamion.setCostoBaseKm(tarifaCamion.getCostoBaseKm());
        }
        return tarifaCamionRepository.save(existingTarifaCamion);
    }

    public TarifaCamion getVigenteById(UUID camionId) {
        return tarifaCamionRepository.findVigentePorCamion(camionId, java.time.LocalDate.now()).orElseThrow(() ->
            new EntityNotFoundException("Tarifa de camión vigente no encontrada"));
    }

    public BigDecimal getCostoPorKm(UUID camionId, Double volumen) {
        TarifaCamion tarifaCamion = getVigenteById(camionId);
        return tarifaCamion.getCostoBaseKm().multiply(BigDecimal.valueOf(volumen * tarifaCamion.getMultiplicadorCapacidad()));
    }

    public void deleteById(UUID id) {

        tarifaCamionRepository.deleteById(id);
    }

}
