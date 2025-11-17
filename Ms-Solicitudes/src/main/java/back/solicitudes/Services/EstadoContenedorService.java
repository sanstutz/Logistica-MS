package back.solicitudes.Services;

import back.solicitudes.Models.EstadoContenedorEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EstadoContenedorService {

    private static final Logger log = LoggerFactory.getLogger(EstadoContenedorService.class);

    public List<Map<String, Object>> findAll() {
        log.info("Obteniendo lista de todos los estados de contenedor");
        List<Map<String, Object>> estados = Arrays.stream(EstadoContenedorEnum.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
        log.debug("Se encontraron {} estados de contenedor", estados.size());
        return estados;
    }
}
