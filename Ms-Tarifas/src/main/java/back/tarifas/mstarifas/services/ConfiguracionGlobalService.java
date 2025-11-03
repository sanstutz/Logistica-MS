package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.models.ConfiguracionGlobal;
import back.tarifas.mstarifas.repositories.ConfiguracionGlobalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ConfiguracionGlobalService {

    @Autowired
    private ConfiguracionGlobalRepository repository;

    public List<ConfiguracionGlobal> findAll() {
        return repository.findAll();
    }

    public ConfiguracionGlobal findById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    public ConfiguracionGlobal findByClave(String clave) {
        return repository.findByClave(clave).orElse(null);
    }

    public ConfiguracionGlobal save(ConfiguracionGlobal config) {
        return repository.save(config);
    }

    public ConfiguracionGlobal update(UUID id, ConfiguracionGlobal datos) {
        ConfiguracionGlobal configuracion = repository.findById(id).orElse(null);
        if (configuracion != null) {
            if (datos.getClave() != null) {
                configuracion.setClave(datos.getClave());
            }
            if (datos.getValor() != null) {
                configuracion.setValor(datos.getValor());
            }
            if (datos.getDescripcion() != null) {
                configuracion.setDescripcion(datos.getDescripcion());
            }
            if (datos.getUnidad() != null) {
                configuracion.setUnidad(datos.getUnidad());
            }
            if (datos.getVigenteDesde() != null) {
                configuracion.setVigenteDesde(datos.getVigenteDesde());
            }
            if (datos.getVigenteHasta() != null) {
                configuracion.setVigenteHasta(datos.getVigenteHasta());
            }
            return repository.save(configuracion);


        }
        return null;
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }
}