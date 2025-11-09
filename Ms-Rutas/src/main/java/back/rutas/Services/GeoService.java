package back.rutas.Services;

import back.rutas.DTOs.DistanciaDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class GeoService {

    @Value("${google.maps.apikey}")
    private String apiKey;

    private final RestClient.Builder builder;

    public double[] getCoordenadas(String direccion) throws Exception {
        RestClient client = builder.baseUrl("https://maps.googleapis.com/maps/api").build();

        // Normalizar a NFC (evita descomposición que cambia bytes)
        String normalizada = direccion == null ? "" : java.text.Normalizer.normalize(direccion, java.text.Normalizer.Form.NFC);

        // Usar UriComponentsBuilder para evitar errores de encoding parcial
        String url = UriComponentsBuilder
                .fromPath("/geocode/json")
                .queryParam("address", normalizada)
                .queryParam("key", apiKey)
                .build()
                .toUriString();

        ResponseEntity<String> response = client.get().uri(url).retrieve().toEntity(String.class);

        JsonNode root = new ObjectMapper().readTree(response.getBody());
        if (!root.path("status").asText().equals("OK")) {
            throw new Exception("Error en la respuesta de Google Maps API: " + root.path("status").asText());
        }
        JsonNode results = root.get("results");
        JsonNode location = results.get(0).get("geometry").get("location");
        return new double[] { location.get("lat").asDouble(), location.get("lng").asDouble() };
    }

    public DistanciaDTO calcularDistancia(String origen, String destino) throws Exception {

        // 1. Construir el cliente RestClient (novedad de Spring 3)
        RestClient client = builder.baseUrl("https://maps.googleapis.com/maps/api").build();

        // 2. Construir la URL con los parámetros
        String url = "/distancematrix/json?origins=" + origen +
                "&destinations=" + destino +
                "&units=metric&key=" + apiKey;

        // 3. Hacer la llamada GET
        ResponseEntity<String> response = client.get()
                .uri(url)
                .retrieve()
                .toEntity(String.class);

        // 4. Parsear la respuesta JSON manualmente
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.getBody());

        if (!root.path("status").asText().equals("OK")) {
            throw new Exception("Error en la respuesta de Google Maps API: " + root.path("status").asText());
        }

        JsonNode leg = root.path("rows").get(0).path("elements").get(0);

        // 5. Crear y devolver nuestro DTO
        DistanciaDTO dto = new DistanciaDTO();
        dto.setOrigen(origen);
        dto.setDestino(destino);
        dto.setKilometros(leg.path("distance").path("value").asDouble() / 1000); // Convertir metros a km
        dto.setDuracion(leg.path("duration").path("value").asInt());
        dto.setDuracionTexto(leg.path("duration").path("text").asText());

        return dto;
    }
}