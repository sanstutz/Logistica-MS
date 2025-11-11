package back.rutas.Services;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import back.rutas.Models.EstadoRuta;

@Service
public class EstadoRutaService {

    public List<Map<String, Object>> findAll() {
        return Arrays.stream(EstadoRuta.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
    }

}
