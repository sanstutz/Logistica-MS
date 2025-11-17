package back.rutas.Services;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import back.rutas.Models.TipoTramo;

@Service
public class TipoTramoService {

    private static final Logger log = LoggerFactory.getLogger(TipoTramoService.class);

    public List<Map<String, Object>> findAll() {
        log.debug("Obteniendo todos los tipos de tramo disponibles");
        List<Map<String, Object>> tipos = Arrays.stream(TipoTramo.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
        log.debug("Se encontraron {} tipos de tramo", tipos.size());
        return tipos;
    }
}
