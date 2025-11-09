package back.rutas.Controllers;

import back.rutas.DTOs.DistanciaDTO;
import back.rutas.Services.GeoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/distancia")
@RequiredArgsConstructor
public class GeoController {

    private final GeoService geoService;

    @GetMapping
    public DistanciaDTO obtenerDistancia(
            @RequestParam String origen,
            @RequestParam String destino) throws Exception {
        try {
            return geoService.calcularDistancia(origen, destino);
        }
        catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}