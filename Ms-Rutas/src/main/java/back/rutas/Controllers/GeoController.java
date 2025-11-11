package back.rutas.Controllers;

import back.rutas.DTOs.DistanciaDTO;
import back.rutas.DTOs.DistanciaGetDTO;
import back.rutas.DTOs.GetCoordenadasDTO;
import back.rutas.Services.GeoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/distancia")
public class GeoController {

    @Autowired
    private GeoService geoService;

    @GetMapping
    public DistanciaDTO obtenerDistancia(
            @RequestBody DistanciaGetDTO dto) {
        return geoService.calcularDistancia(dto);

    }

    @GetMapping("/coordenadas")
    public ResponseEntity<?> obtenerCoordenadas(@RequestBody GetCoordenadasDTO direccion) {
        try {
            double[] coordenadas = geoService.getCoordenadas(direccion);
            return ResponseEntity.ok(coordenadas);
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}