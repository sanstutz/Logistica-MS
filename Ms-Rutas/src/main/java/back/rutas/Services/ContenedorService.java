package back.rutas.Services;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import back.rutas.DTOs.Solicitudes.ContenedorResumenDTO;
import back.rutas.DTOs.Solicitudes.SolicitudGetDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ContenedorService{
    @Autowired
    private RestClient restClientSolicitudes;

    public ContenedorResumenDTO getContenedorResumenBySolicitudId(UUID solicitudId) {
        try {
            ResponseEntity<SolicitudGetDTO> response = restClientSolicitudes.get()
                    .uri("/{id}", solicitudId)
                    .retrieve()
                    .toEntity(SolicitudGetDTO.class);
            if (response.getBody() == null || response.getBody().getContenedor() == null)
                throw new EntityNotFoundException("No se encontro una solicitud con es id " + solicitudId + " con contenedor");
            return response.getBody().getContenedor();
        }
        catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new EntityNotFoundException("No se encontro una solicitud con el id " + solicitudId);
            }
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
    }

    public double[] obtenerDimensionesContenedor(UUID solicitudId) {
        double volumen;
        double peso;
        try {
            ResponseEntity<SolicitudGetDTO> response = restClientSolicitudes.get()
                    .uri("/{id}", solicitudId)
                    .retrieve()
                    .toEntity(SolicitudGetDTO.class);
            if (response.getBody() == null || response.getBody().getContenedor() == null)
                throw new EntityNotFoundException("No se encontro una solicitud con es id " + solicitudId + " con contenedor");
            ContenedorResumenDTO contenedor = response.getBody().getContenedor();
            peso = contenedor.getPeso();
            volumen = contenedor.getVolumen();
        }
        catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new EntityNotFoundException("No se encontro una solicitud con el id " + solicitudId);
            }
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        return new double[]{volumen, peso};
    }
}
