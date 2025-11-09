package back.solicitudes.Services;

import back.solicitudes.Models.EstadoContenedorEnum;
import back.solicitudes.Repositories.EstadoContenedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EstadoContenedorService {
    @Autowired
    private EstadoContenedorRepository estadoContenedorRepository;

    public List<Map<String, Object>> findAll() {
        return Arrays.stream(EstadoContenedorEnum.values())
                .map(estado -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("nombre", estado.name());
                    map.put("displayName", estado.getDisplayName());
                    return map;
                })
                .collect(Collectors.toList());
    }
}

