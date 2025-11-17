package back.flota.msflota.services;

import back.flota.msflota.models.EstadoCamion;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EstadoCamionService {
    private static final Logger logger = LoggerFactory.getLogger(EstadoCamionService.class);

    public List<Map<String, Object>> findAll() {
        logger.info("Obteniendo todos los estados de camion disponibles");
        List<Map<String, Object>> estados = Arrays.stream(EstadoCamion.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
        logger.info("Se encontraron {} estados de camion", estados.size());
        return estados;
    }
}
