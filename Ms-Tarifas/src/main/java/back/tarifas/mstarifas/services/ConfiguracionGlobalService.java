package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import back.tarifas.mstarifas.repositories.ConfiguracionGlobalRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ConfiguracionGlobalService {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionGlobalService.class);

    @Autowired
    private ConfiguracionGlobalRepository repository;

    public List<ConfiguracionGlobal> findAll() {
        log.info("Iniciando búsqueda de todas las configuraciones globales");
        List<ConfiguracionGlobal> configuraciones = repository.findAll();
        log.info("Se encontraron {} configuraciones globales", configuraciones.size());
        return configuraciones;
    }

    public ConfiguracionGlobal findById(UUID id) {
        log.info("Buscando configuración global con id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Configuración Global no encontrada con id: {}", id);
                    return new EntityNotFoundException("Configuración Global no encontrada con id: " + id);
                });
    }

    public List<ConfiguracionGlobal> findByClave(String clave) {
        log.info("Buscando configuraciones globales con clave: {}", clave);
        return repository.findByClave(clave)
                .orElseThrow(() -> {
                    log.error("No se encontraron configuraciones con clave: {}", clave);
                    return new EntityNotFoundException("No se encontraron configuraciones con clave: " + clave);
                });
    }

    public ConfiguracionGlobal save(ConfiguracionGlobal config) {
        log.info("Guardando nueva configuración global con clave: {}", config.getClave());
        ConfiguracionGlobal savedConfig = repository.save(config);
        log.info("Configuración global guardada exitosamente con id: {}", savedConfig.getId());
        return savedConfig;
    }

    public ConfiguracionGlobal update(UUID id, ConfiguracionGlobal datos) {
        log.info("Actualizando configuración global con id: {}", id);
        ConfiguracionGlobal c = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Configuración Global no encontrada con id: {} para actualizar", id);
                    return new EntityNotFoundException("Configuración Global no encontrada con id: " + id);
                });

        if (datos.getClave() != null) c.setClave(datos.getClave());
        if (datos.getValor() != null) c.setValor(datos.getValor());
        if (datos.getDescripcion() != null) c.setDescripcion(datos.getDescripcion());
        if (datos.getUnidad() != null) c.setUnidad(datos.getUnidad());
        if (datos.getVigenteDesde() != null) c.setVigenteDesde(datos.getVigenteDesde());
        if (datos.getVigenteHasta() != null) c.setVigenteHasta(datos.getVigenteHasta());

        ConfiguracionGlobal updated = repository.save(c);
        log.info("Configuración global actualizada exitosamente con id: {}", id);
        return updated;
    }

    public void delete(UUID id) {
        log.info("Eliminando configuración global con id: {}", id);
        repository.deleteById(id);
        log.info("Configuración global eliminada exitosamente con id: {}", id);
    }

    public double obtenerValorVigente(String clave) {
        log.info("Obteniendo valor vigente para clave: {}", clave);
        LocalDate hoy = LocalDate.now();
        return repository.findVigentePorClave(clave, hoy)
                .filter(cfg -> (cfg.getVigenteDesde() == null || !hoy.isBefore(cfg.getVigenteDesde()))
                        && (cfg.getVigenteHasta() == null || !hoy.isAfter(cfg.getVigenteHasta())))
                .map(cfg -> {
                    log.info("Valor vigente encontrado para clave {}: {}", clave, cfg.getValor());
                    return cfg.getValor();
                })
                .orElseThrow(() -> {
                    log.error("No hay configuración vigente para clave: {}", clave);
                    return new IllegalStateException("No hay configuración vigente para clave: " + clave);
                });
    }

    public double obtenerPrecioCombustible() {
        log.info("Obteniendo precio de combustible");
        double precio = obtenerValorVigente("valor_litro_combustible");
        log.info("Precio de combustible obtenido: {}", precio);
        return precio;
    }

    public double obtenerConsumoPromedio() {
        log.info("Obteniendo consumo promedio");
        double consumo = obtenerValorVigente("consumo_promedio_litro_km");
        log.info("Consumo promedio obtenido: {}", consumo);
        return consumo;
    }

    public double obtenerCostoPromedioDeposito() {
        log.info("Obteniendo costo promedio de depósito");
        double costo = obtenerValorVigente("costo_promedio_deposito");
        log.info("Costo promedio de depósito obtenido: {}", costo);
        return costo;
    }

    public double obtenerCargoFijoPorTramo() {
        log.info("Obteniendo cargo fijo por tramo");
        double cargo = obtenerValorVigente("cargo_fijo_por_tramo");
        log.info("Cargo fijo por tramo obtenido: {}", cargo);
        return cargo;
    }
}