package back.rutas.Services;

import back.rutas.DTOs.DistanciaDTO;
import back.rutas.DTOs.DistanciaGetDTO;
import back.rutas.DTOs.GetCoordenadasDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class GeoService {

    private static final Logger log = LoggerFactory.getLogger(GeoService.class);

    @Value("${google.maps.apikey}")
    private String apiKey;

    @Autowired
    private RestClient restClientMaps;


    public double[] getCoordenadas(GetCoordenadasDTO direccion) {
        log.info("Obteniendo coordenadas para dirección: {}", direccion.getDireccion());
        try {
            if (direccion.getDireccion() == null) {
                log.error("La dirección está vacía");
                throw new IllegalArgumentException("La dirección no puede estar vacía");
            }

            // Normalizar texto (para evitar problemas con tildes)
            String normalizada = java.text.Normalizer.normalize(
                    direccion.getDireccion(),
                    java.text.Normalizer.Form.NFC
            );
            log.debug("Dirección normalizada: {}", normalizada);

            String url = UriComponentsBuilder
                    .fromPath("/geocode/json")
                    .queryParam("address", normalizada)
                    .queryParam("key", apiKey)
                    .toUriString();

            ResponseEntity<String> response = restClientMaps.get()
                    .uri(url)
                    .retrieve()
                    .toEntity(String.class);

            JsonNode root = new ObjectMapper().readTree(response.getBody());
            if (!"OK".equals(root.path("status").asText())) {
                log.error("Error en Google Maps API: {}", root.path("status").asText());
                throw new RuntimeException("Error en Google Maps API: " + root.path("status").asText());
            }

            JsonNode results = root.path("results");
            if (results.isEmpty()) {
                log.warn("No se encontraron resultados para la dirección: {}", direccion.getDireccion());
                throw new RuntimeException("No se encontraron resultados para la dirección: " + direccion);
            }

            JsonNode location = results.get(0).path("geometry").path("location");
            double[] coordenadas = new double[]{
                    location.path("lat").asDouble(),
                    location.path("lng").asDouble()
            };
            log.info("Coordenadas obtenidas: [{}, {}]", coordenadas[0], coordenadas[1]);
            return coordenadas;

        } catch (Exception e) {
            log.error("Error al obtener coordenadas: {}", e.getMessage(), e);
            throw new RuntimeException("Error al obtener coordenadas: " + e.getMessage(), e);
        }
    }

    public DistanciaDTO calcularDistancia(DistanciaGetDTO dto) {
        log.debug("Calculando distancia entre ({}, {}) y ({}, {})",
                  dto.getOrigenLat(), dto.getOrigenLon(), dto.getDestinoLat(), dto.getDestinoLon());
        try {
            // 1. Convertir coordenadas a formato "lat,lon"
            String origen = buildCoordinateString(dto.getOrigenLat(), dto.getOrigenLon());
            String destino = buildCoordinateString(dto.getDestinoLat(), dto.getDestinoLon());

            // 2. Construir URL segura
            String url = UriComponentsBuilder
                    .fromPath("/distancematrix/json")
                    .queryParam("origins", origen)
                    .queryParam("destinations", destino)
                    .queryParam("units", "metric")
                    .queryParam("mode", "driving")
                    .queryParam("key", apiKey)
                    .toUriString();

            // 3. Llamar a la API
            ResponseEntity<String> response = restClientMaps.get()
                    .uri(url)
                    .retrieve()
                    .toEntity(String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());

            // 4. Validar respuesta
            String apiStatus = root.path("status").asText();
            if (!"OK".equals(apiStatus)) {
                log.error("Error en Google Maps API: {}", apiStatus);
                throw new RuntimeException("Error en Google Maps API: " + apiStatus);
            }

            JsonNode element = root.path("rows").get(0).path("elements").get(0);
            String elementStatus = element.path("status").asText();
            if (!"OK".equals(elementStatus)) {
                log.error("Error al calcular distancia (element.status): {}", elementStatus);
                throw new RuntimeException("Error al calcular distancia (element.status): " + elementStatus);
            }

            // 5. Crear y devolver DTO
            DistanciaDTO distancia = new DistanciaDTO();
            distancia.setOrigen(origen);
            distancia.setDestino(destino);
            distancia.setKilometros(element.path("distance").path("value").asDouble() / 1000.0);
            int duracionMin = (int) Math.ceil(element.path("duration").path("value").asDouble() / 60.0);
            distancia.setDuracion(duracionMin);

            log.debug("Distancia calculada: {} km, {} min", distancia.getKilometros(), duracionMin);
            return distancia;

        } catch (Exception e) {
            log.error("Error al calcular distancia con Google Maps API: {}", e.getMessage(), e);
            throw new RuntimeException("Error al calcular distancia con Google Maps API: " + e.getMessage(), e);
        }
    }

    private String buildCoordinateString(double lat, double lon) {
        if (lat < -90 || lat > 90) {
            log.error("Latitud fuera de rango: {}", lat);
            throw new IllegalArgumentException("Latitud fuera de rango (-90 a 90): " + lat);
        }
        if (lon < -180 || lon > 180) {
            log.error("Longitud fuera de rango: {}", lon);
            throw new IllegalArgumentException("Longitud fuera de rango (-180 a 180): " + lon);
        }
        return lat + "," + lon;
    }

}