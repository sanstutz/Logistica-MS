package back.rutas.Services;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import back.rutas.DTOs.Solicitudes.ContenedorResumenDTO;
import back.rutas.DTOs.Solicitudes.SolicitudGetDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ContenedorService{

    private static final Logger log = LoggerFactory.getLogger(ContenedorService.class);

    @Autowired
    private RestClient restClientSolicitudes;

    public ContenedorResumenDTO getContenedorResumenBySolicitudId(UUID solicitudId) {
        log.info("Obteniendo resumen del contenedor para solicitud: {}", solicitudId);
        try {
            ResponseEntity<SolicitudGetDTO> response = restClientSolicitudes.get()
                    .uri("/{id}", solicitudId)
                    .retrieve()
                    .toEntity(SolicitudGetDTO.class);
            if (response.getBody() == null || response.getBody().getContenedor() == null) {
                log.error("No se encontró contenedor para la solicitud: {}", solicitudId);
                throw new EntityNotFoundException("No se encontro una solicitud con es id " + solicitudId + " con contenedor");
            }
            ContenedorResumenDTO contenedor = response.getBody().getContenedor();
            log.info("Contenedor encontrado - ID: {}, Volumen: {} m³, Peso: {} kg",
                     contenedor.getId(), contenedor.getVolumen(), contenedor.getPeso());
            return contenedor;
        }
        catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                log.error("Solicitud no encontrada: {}", solicitudId);
                throw new EntityNotFoundException("No se encontro una solicitud con el id " + solicitudId);
            }
            log.error("Error al comunicarse con el servicio de solicitudes: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            log.error("Error de conexión con el servicio de solicitudes: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
    }

    public double[] obtenerDimensionesContenedor(UUID solicitudId) {
        log.debug("Obteniendo dimensiones del contenedor para solicitud: {}", solicitudId);
        double volumen;
        double peso;
        try {
            ResponseEntity<SolicitudGetDTO> response = restClientSolicitudes.get()
                    .uri("/{id}", solicitudId)
                    .retrieve()
                    .toEntity(SolicitudGetDTO.class);
            if (response.getBody() == null || response.getBody().getContenedor() == null) {
                log.error("No se encontró contenedor para la solicitud: {}", solicitudId);
                throw new EntityNotFoundException("No se encontro una solicitud con es id " + solicitudId + " con contenedor");
            }
            ContenedorResumenDTO contenedor = response.getBody().getContenedor();
            peso = contenedor.getPeso();
            volumen = contenedor.getVolumen();
            log.debug("Dimensiones obtenidas - Volumen: {} m³, Peso: {} kg", volumen, peso);
        }
        catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                log.error("Solicitud no encontrada: {}", solicitudId);
                throw new EntityNotFoundException("No se encontro una solicitud con el id " + solicitudId);
            }
            log.error("Error al comunicarse con el servicio de solicitudes: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            log.error("Error de conexión con el servicio de solicitudes: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        return new double[]{volumen, peso};
    }
}
