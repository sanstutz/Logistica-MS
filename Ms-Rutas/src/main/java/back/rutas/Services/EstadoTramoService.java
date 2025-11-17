package back.rutas.Services;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import back.rutas.Models.EstadoTramo;

@Service
public class EstadoTramoService {

    private static final Logger log = LoggerFactory.getLogger(EstadoTramoService.class);

    public List<Map<String, Object>> findAll() {
        log.debug("Obteniendo todos los estados de tramo disponibles");
        List<Map<String, Object>> estados = Arrays.stream(EstadoTramo.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
        log.debug("Se encontraron {} estados de tramo", estados.size());
        return estados;
    }
}
