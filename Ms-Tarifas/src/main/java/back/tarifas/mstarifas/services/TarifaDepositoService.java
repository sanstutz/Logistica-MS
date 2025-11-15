package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.TarifaDeposito;
import back.tarifas.mstarifas.repositories.TarifaDepositoRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TarifaDepositoService {
    @Autowired
    private TarifaDepositoRepository repository;


    public List<TarifaDeposito> findAll() {
        return repository.findAll();
    }

    public TarifaDeposito findById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    public TarifaDeposito save(TarifaDeposito tarifa) {
        return repository.save(tarifa);
    }

    public TarifaDeposito update(UUID id, TarifaDeposito datos) {
        return repository.findById(id).map(t -> {
            if (datos.getDepositoId() != null)
                t.setDepositoId(datos.getDepositoId());
            if (datos.getCostoEstadiaDiaria() != null)
                t.setCostoEstadiaDiaria(datos.getCostoEstadiaDiaria());
            if (datos.getFechaVigenciaDesde() != null)
                t.setFechaVigenciaDesde(datos.getFechaVigenciaDesde());
            if (datos.getFechaVigenciaHasta() != null)
                t.setFechaVigenciaHasta(datos.getFechaVigenciaHasta());
            return repository.save(t);
        }).orElseThrow(() -> new EntityNotFoundException("Tarifa de depósito no encontrada para actualizar"));
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public TarifaDeposito findVigenteById(UUID depositoId) {
        Optional<TarifaDeposito> tarifaOpt = repository.findVigentePorDeposito(depositoId, LocalDate.now());
        return tarifaOpt.orElseThrow(() ->
                new EntityNotFoundException("No hay tarifa vigente para el depósito con ID: " + depositoId));
    }

    public double getCostoEstadiaDiaria(UUID depositoId) {
        TarifaDeposito tarifa = findVigenteById(depositoId);

        LocalDate hoy = LocalDate.now();
        if (tarifa.getFechaVigenciaDesde() != null && hoy.isBefore(tarifa.getFechaVigenciaDesde()))
            throw new EntityNotFoundException("La tarifa aún no está vigente");
        if (tarifa.getFechaVigenciaHasta() != null && hoy.isAfter(tarifa.getFechaVigenciaHasta()))
            throw new EntityNotFoundException("La tarifa está vencida");

        return tarifa.getCostoEstadiaDiaria();
    }

    public double getTarifaPromedioDeposito() {
        List<TarifaDeposito> tarifasVigentes = repository.findAllVigentes(LocalDate.now());

        if (tarifasVigentes.isEmpty()) {
            throw new EntityNotFoundException("No existen tarifas vigentes de depósitos");
        }

        double suma = tarifasVigentes.stream()
                .mapToDouble(TarifaDeposito::getCostoEstadiaDiaria)
                .sum();

        return Math.round((suma / tarifasVigentes.size()) * 100.0) / 100.0; // 2 decimales
    }
}