package back.tarifas.mstarifas.services;
import back.tarifas.mstarifas.models.TarifaCamion;
import back.tarifas.mstarifas.models.TarifaContenedor;
import back.tarifas.mstarifas.repositories.TarifaContenedorRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TarifaContenedorService {
    @Autowired
    private TarifaContenedorRepository repository;

    public List<TarifaContenedor> findAll() {
        return repository.findAll();
    }
    public TarifaContenedor findById(UUID id) {
        return repository.findById(id).orElse(null);
    }
    public TarifaContenedor save(TarifaContenedor tarifa) {
        return repository.save(tarifa);
    }

    public TarifaContenedor update(UUID id, TarifaContenedor datos) {
        return repository.findById(id).map(t -> {
            if (datos.getDescripcion() != null) t.setDescripcion(datos.getDescripcion());
            if (datos.getRangoPesoMin() != null) t.setRangoVolumenMin(datos.getRangoVolumenMin());
            if (datos.getRangoPesoMax() != null) t.setRangoVolumenMax(datos.getRangoVolumenMax());
            if (datos.getRangoPesoMin() != null) t.setRangoPesoMin(datos.getRangoPesoMin());
            if (datos.getRangoPesoMax() != null)t.setRangoPesoMax(datos.getRangoPesoMax());
            if (datos.getCostoKmBase() != null)t.setCostoKmBase(datos.getCostoKmBase());
            if (datos.getVigenteDesde() != null)t.setVigenteDesde(datos.getVigenteDesde());
            if (datos.getVigenteHasta() != null)t.setVigenteHasta(datos.getVigenteHasta());
            return repository.save(t);
        }).orElse(null);
    }

    public TarifaContenedor getTarifaVigente(Double volumen, Double peso) {
        Optional<TarifaContenedor> tarifaOpt = repository.findVigenteFor(volumen, peso, LocalDate.now());
        return tarifaOpt.orElseThrow(() -> new EntityNotFoundException("Tarifa vigente no encontrada"));
    }

    public BigDecimal getCostoPorKmBase(Double volumen, Double peso) {
        TarifaContenedor tarifa = getTarifaVigente(volumen, peso);
        return tarifa.getCostoKmBase();
    }

    public void delete(UUID id) { repository.deleteById(id); }
}