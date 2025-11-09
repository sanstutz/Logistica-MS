package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.TarifaDeposito;
import back.tarifas.mstarifas.repositories.TarifaDepositoRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TarifaDepositoService {
    @Autowired
    private TarifaDepositoRepository repository;

    public List<TarifaDeposito> findAll() { return repository.findAll(); }
    public TarifaDeposito findById(UUID id) { return repository.findById(id).orElse(null); }
    public TarifaDeposito save(TarifaDeposito tarifa) { return repository.save(tarifa); }

    public TarifaDeposito update(UUID id, TarifaDeposito datos) {
        return repository.findById(id).map(t -> {
            if (datos.getDepositoId() != null) t.setDepositoId(datos.getDepositoId());
            if (datos.getCostoEstadiaDiaria() != null) t.setCostoEstadiaDiaria(datos.getCostoEstadiaDiaria());
            if (datos.getFechaVigenciaDesde() != null) t.setFechaVigenciaDesde(datos.getFechaVigenciaDesde());
            if (datos.getFechaVigenciaHasta() != null) t.setFechaVigenciaHasta(datos.getFechaVigenciaHasta());
            return repository.save(t);
        }).orElse(null);
    }

    public TarifaDeposito findVigenteById(UUID depositoId) {
        Optional<TarifaDeposito> tarifa = repository.findVigentePorDeposito(depositoId, LocalDate.now());
        return tarifa.orElseThrow(() -> new EntityNotFoundException("Tarifa de depósito vigente no encontrada"));
    }

    public BigDecimal getCostoEstadiaDiaria(UUID depositoId) {
        TarifaDeposito tarifa = findVigenteById(depositoId);
        return tarifa.getCostoEstadiaDiaria();
    }

    public void delete(UUID id) { repository.deleteById(id); }
}