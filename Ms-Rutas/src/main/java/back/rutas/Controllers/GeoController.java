package back.rutas.Controllers;

import back.rutas.DTOs.DistanciaDTO;
import back.rutas.DTOs.DistanciaGetDTO;
import back.rutas.DTOs.GetCoordenadasDTO;
import back.rutas.Services.GeoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/distancia")
public class GeoController {

    private static final Logger log = LoggerFactory.getLogger(GeoController.class);

    @Autowired
    private GeoService geoService;

    @GetMapping
    public DistanciaDTO obtenerDistancia(
            @RequestBody DistanciaGetDTO dto) {
        log.info("GET /api/distancia - Calculando distancia entre origen ({}, {}) y destino ({}, {})",
                dto.getOrigenLat(), dto.getOrigenLon(), dto.getDestinoLat(), dto.getDestinoLon());
        DistanciaDTO distancia = geoService.calcularDistancia(dto);
        log.info("GET /api/distancia - Distancia calculada: {} km, {} min",
                distancia.getKilometros(), distancia.getDuracion());
        return distancia;
    }

    @GetMapping("/coordenadas")
    public ResponseEntity<?> obtenerCoordenadas(@RequestBody GetCoordenadasDTO direccion) {
        log.info("GET /api/distancia/coordenadas - Obteniendo coordenadas para dirección: {}", direccion.getDireccion());
        try {
            double[] coordenadas = geoService.getCoordenadas(direccion);
            log.info("GET /api/distancia/coordenadas - Coordenadas obtenidas: [{}, {}]", coordenadas[0], coordenadas[1]);
            return ResponseEntity.ok(coordenadas);
        }
        catch (Exception e) {
            log.error("GET /api/distancia/coordenadas - Error al obtener coordenadas: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}