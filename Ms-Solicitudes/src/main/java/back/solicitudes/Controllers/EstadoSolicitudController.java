package back.solicitudes.Controllers;

import back.solicitudes.Models.EstadoSolicitudEnum;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/estados-solicitud")
public class EstadoSolicitudController {

    @GetMapping
    public List<Map<String, String>> findAll() {
        return Arrays.stream(EstadoSolicitudEnum.values())
                .map(estado -> Map.of(
                        "nombre", estado.name(),
                        "displayName", estado.getDisplayName()
                ))
                .collect(Collectors.toList());
    }

    @GetMapping("/{nombre}")
    public Map<String, String> findByNombre(@PathVariable String nombre) {
        EstadoSolicitudEnum estado = EstadoSolicitudEnum.valueOf(nombre.toUpperCase());
        return Map.of(
                "nombre", estado.name(),
                "displayName", estado.getDisplayName()
        );
    }
}
