package back.solicitudes.Controllers;

import back.solicitudes.Models.EstadoContenedorEnum;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/estados-contenedor")
public class EstadoContenedorController {

    @GetMapping
    public List<Map<String, String>> getEstadosContenedor(){
        return Arrays.stream(EstadoContenedorEnum.values())
                .map(estado -> Map.of(
                        "nombre", estado.name(),
                        "displayName", estado.getDisplayName()
                ))
                .collect(Collectors.toList());
    }

    @GetMapping("/{nombre}")
    public Map<String, String> getEstadoContenedorByNombre(@PathVariable String nombre){
        EstadoContenedorEnum estado = EstadoContenedorEnum.valueOf(nombre.toUpperCase());
        return Map.of(
                "nombre", estado.name(),
                "displayName", estado.getDisplayName()
        );
    }
}
