package back.rutas.Services;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import back.rutas.Models.EstadoRuta;

@Service
public class EstadoRutaService {

    private static final Logger log = LoggerFactory.getLogger(EstadoRutaService.class);

    public List<Map<String, Object>> findAll() {
        log.debug("Obteniendo todos los estados de ruta disponibles");
        List<Map<String, Object>> estados = Arrays.stream(EstadoRuta.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
        log.debug("Se encontraron {} estados de ruta", estados.size());
        return estados;
    }

}
