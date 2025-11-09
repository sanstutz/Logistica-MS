package back.solicitudes.Services;

import back.solicitudes.Models.EstadoSolicitudEnum;
import back.solicitudes.Repositories.EstadoSolicitudRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EstadoSolicitudService {
    @Autowired
    private EstadoSolicitudRepository estadoSolicitudRepository;

    public List<Map<String, Object>> findAll() {
        return Arrays.stream(EstadoSolicitudEnum.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
    }



}
