package back.flota.msflota.services;

import back.flota.msflota.models.EstadoCamion;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EstadoCamionService {

    public List<Map<String, Object>> findAll() {
        return Arrays.stream(EstadoCamion.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
    }
}
