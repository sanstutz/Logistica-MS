package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import back.tarifas.mstarifas.repositories.ConfiguracionGlobalRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ConfiguracionGlobalService {

    @Autowired
    private ConfiguracionGlobalRepository repository;

    public List<ConfiguracionGlobal> findAll() {
        return repository.findAll();
    }

    public ConfiguracionGlobal findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Configuración Global no encontrada con id: " + id));
    }

    public List<ConfiguracionGlobal> findByClave(String clave) {
        return repository.findByClave(clave)
                .orElseThrow(() -> new EntityNotFoundException("No se encontraron configuraciones con clave: " + clave));
    }

    public ConfiguracionGlobal save(ConfiguracionGlobal config) {
        return repository.save(config);
    }

    public ConfiguracionGlobal update(UUID id, ConfiguracionGlobal datos) {
        ConfiguracionGlobal c = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Configuración Global no encontrada con id: " + id));

        if (datos.getClave() != null) c.setClave(datos.getClave());
        if (datos.getValor() != null) c.setValor(datos.getValor());
        if (datos.getDescripcion() != null) c.setDescripcion(datos.getDescripcion());
        if (datos.getUnidad() != null) c.setUnidad(datos.getUnidad());
        if (datos.getVigenteDesde() != null) c.setVigenteDesde(datos.getVigenteDesde());
        if (datos.getVigenteHasta() != null) c.setVigenteHasta(datos.getVigenteHasta());

        return repository.save(c);
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }

    public double obtenerValorVigente(String clave) {
        LocalDate hoy = LocalDate.now();
        return repository.findVigentePorClave(clave, hoy)
                .filter(cfg -> (cfg.getVigenteDesde() == null || !hoy.isBefore(cfg.getVigenteDesde()))
                        && (cfg.getVigenteHasta() == null || !hoy.isAfter(cfg.getVigenteHasta())))
                .map(ConfiguracionGlobal::getValor)
                .orElseThrow(() -> new IllegalStateException("No hay configuración vigente para clave: " + clave));
    }

    public double obtenerPrecioCombustible() {
        return obtenerValorVigente("valor_litro_combustible");
    }

    public double obtenerConsumoPromedio() {
        return obtenerValorVigente("consumo_promedio_litro_km");
    }

    public double obtenerCostoPromedioDeposito() {
        return obtenerValorVigente("costo_promedio_deposito");
    }

    public double obtenerCargoGestionTramo() {
        return obtenerValorVigente("cargo_gestion_tramo");
    }

    public double obtenerCargoFijoPorTramo() {
        return obtenerValorVigente("cargo_fijo_por_tramo");
    }
}