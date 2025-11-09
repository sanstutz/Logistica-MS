package back.rutas.Controllers;

import back.rutas.DTOs.DistanciaDTO;
import back.rutas.Services.GeoService;
import lombok.RequiredArgsConstructor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.ResponseEntity;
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

    @GetMapping("/coordenadas")
    public ResponseEntity<?> obtenerCoordenadas(@RequestParam String direccion) throws Exception {
        try {
            double[] coordenadas = geoService.getCoordenadas(direccion);
            return ResponseEntity.ok(coordenadas);
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}