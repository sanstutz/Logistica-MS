package back.solicitudes.Services;

import back.solicitudes.Models.EstadoSolicitudEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EstadoSolicitudService {

    private static final Logger log = LoggerFactory.getLogger(EstadoSolicitudService.class);

    public List<Map<String, Object>> findAll() {
        log.info("Obteniendo lista de todos los estados de solicitud");
        List<Map<String, Object>> estados = Arrays.stream(EstadoSolicitudEnum.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
        log.debug("Se encontraron {} estados de solicitud", estados.size());
        return estados;
    }



}
