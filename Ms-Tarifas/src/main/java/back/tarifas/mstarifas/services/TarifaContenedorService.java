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

    /* =====================================================
     * CRUD BÁSICO
     * ===================================================== */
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

            return repository.save(t);
        }).orElseThrow(() ->
                new EntityNotFoundException("Tarifa de contenedor no encontrada para actualizar"));
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }


    /* =====================================================
     * LÓGICA DE NEGOCIO
     * ===================================================== */

    /**
     * Busca la tarifa vigente según volumen y peso del contenedor.
     * Debe coincidir dentro de los rangos configurados y estar vigente hoy.
     */
    public TarifaContenedor getTarifaVigente(double volumen, double peso) {
        Optional<TarifaContenedor> tarifaOpt =
                repository.findVigenteFor(volumen, peso, LocalDate.now());

        return tarifaOpt.orElseThrow(() ->
                new EntityNotFoundException("No existe tarifa vigente para ese rango de peso/volumen"));
    }

    /**
     * Devuelve el costo base por km según la tarifa vigente.
     */
    public double getCostoPorKmBase(double volumen, double peso) {
        TarifaContenedor tarifa = getTarifaVigente(volumen, peso);

        // Validación adicional de vigencia
        LocalDate hoy = LocalDate.now();
        if (tarifa.getVigenteDesde() != null && hoy.isBefore(tarifa.getVigenteDesde()))
            throw new EntityNotFoundException("Tarifa aún no vigente");
        if (tarifa.getVigenteHasta() != null && hoy.isAfter(tarifa.getVigenteHasta()))
            throw new EntityNotFoundException("Tarifa vencida");

        return tarifa.getCostoKmBase();
    }
}