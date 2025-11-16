package back.flota.msflota.services;

import back.flota.msflota.DTOs.camion.*;
import back.flota.msflota.DTOs.tarifas.TarifaCamionDTO;
import back.flota.msflota.Mappers.CamionMapper;
import back.flota.msflota.models.Camion;
import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.models.Transportista;
import back.flota.msflota.repositories.CamionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CamionService {
    @Autowired
    private CamionRepository camionRepository;

    @Autowired
    private TransportistaService transportistaService;

    @Autowired
    private RestClient restClientTarifas;

    public List<CamionDTO> findAll() {
        List<Camion> camiones = camionRepository.findAll();
        return CamionMapper.INSTANCE.camionToCamionDTO(camiones);
    }

    public List<CamionDTO> findDisponibles() {
        List<Camion> camiones = camionRepository.findByEstado(EstadoCamion.DISPONIBLE);
        return CamionMapper.INSTANCE.camionToCamionDTO(camiones);
    }

    public CamionDetalleDTO findById(UUID id) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id));
        return CamionMapper.INSTANCE.camionToCamionDetalleDTO(camion);
    }

    public CamionDTO save(CamionCreateDTO dto) {
        Camion camion = CamionMapper.INSTANCE.camionCreacionDTOToCamion(dto);

        if (camion.getAnio() >= LocalDate.now().getYear()) {
            throw new IllegalArgumentException("El año del camion no puede ser mayor o igual al año actual.");
        }

        Transportista transportista = transportistaService.findTransportistaById(dto.getTransportistaId());
        camion.setTransportista(transportista);
        camion.setEstado(EstadoCamion.DISPONIBLE);

        Camion savedCamion = camionRepository.save(camion);

        // esto tiene que ir despues de guardar el camion para tener el ID
        HttpStatusCode status = crearTarifa(camion, dto.getCostoBaseKm());
        if (!status.is2xxSuccessful()) {
            camionRepository.deleteById(savedCamion.getId()); // no guardar camiones sin tarifa
            throw new RuntimeException( "Error al crear la tarifa remota para el camion");
        }

        return CamionMapper.INSTANCE.camionToCamionDTO(savedCamion);
    }

    public CamionDTO update(UUID id, CamionCreateDTO camionDetails) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id));

        if (camionDetails.getCostoBaseKm() != camion.getCostoBaseKm()) {
            HttpStatusCode status = actualizarTarifa(camion, camionDetails.getCostoBaseKm());
            if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
                status = crearTarifa(camion, camionDetails.getCostoBaseKm());
            }
            if (!status.is2xxSuccessful()) {
                throw new RuntimeException("Error al actualizar la tarifa remota para el camion.");
            }
        }

        Transportista transportista = transportistaService.findTransportistaById(camionDetails.getTransportistaId());
        camion.setTransportista(transportista);
        camion.setDominio(camionDetails.getDominio());
        camion.setMarca(camionDetails.getMarca());
        camion.setModelo(camionDetails.getModelo());
        camion.setCapacidadPeso(camionDetails.getCapacidadPeso());
        camion.setCapacidadVolumen(camionDetails.getCapacidadVolumen());
        camion.setAnio(camionDetails.getAnio());
        camion.setCostoBaseKm(camionDetails.getCostoBaseKm());
        camion.setConsumoPromedioLitro(camionDetails.getConsumoPromedioLitro());

        Camion updatedCamion = camionRepository.save(camion);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public CamionDTO partialUpdate(UUID id, CamionPartialUpdateDTO camionDetails) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id));

        if (camionDetails.getTransportistaId() != null) {
            Transportista transportista = transportistaService
                    .findTransportistaById(camionDetails.getTransportistaId());
            camion.setTransportista(transportista);
        }

        if (camionDetails.getDominio() != null) {
            camion.setDominio(camionDetails.getDominio());
        }
        if (camionDetails.getMarca() != null) {
            camion.setMarca(camionDetails.getMarca());
        }
        if (camionDetails.getModelo() != null) {
            camion.setModelo(camionDetails.getModelo());
        }
        if (camionDetails.getCapacidadPeso() != null) {
            camion.setCapacidadPeso(camionDetails.getCapacidadPeso());
        }
        if (camionDetails.getCapacidadVolumen() != null) {
            camion.setCapacidadVolumen(camionDetails.getCapacidadVolumen());
        }
        if (camionDetails.getAnio() != null) {
            camion.setAnio(camionDetails.getAnio());
        }
        if (camionDetails.getConsumoPromedioLitro() != null) {
            camion.setConsumoPromedioLitro(camionDetails.getConsumoPromedioLitro());
        }
        if (camionDetails.getCostoBaseKm() != null) {
            if (camionDetails.getCostoBaseKm() != camion.getCostoBaseKm()) {
                HttpStatusCode status = actualizarTarifa(camion, camionDetails.getCostoBaseKm());
                if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    status = crearTarifa(camion, camionDetails.getCostoBaseKm());
                }
                if (!status.is2xxSuccessful()) {
                    throw new RuntimeException("Error al actualizar la tarifa remota para el camion.");
                }
            }
            camion.setCostoBaseKm(camionDetails.getCostoBaseKm());
        }

        Camion updatedCamion = camionRepository.save(camion);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public void deleteById(UUID id) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id));
        HttpStatusCode status = borrarTarifa(camion);
        if (!status.is2xxSuccessful()) {
            // hacer un warning nomas
            /*
             * throw new RestClientException(
             * "Error al borrar la tarifa remota para el camion. Código de estado: " +
             * status);
             */
        }
        camionRepository.delete(camion);
    }

    private HttpStatusCode crearTarifa(Camion camion, double tarifa) {
        TarifaCamionDTO dto = new TarifaCamionDTO(
                camion.getId(),
                "Tarifa para camion " + camion.getDominio(),
                tarifa,
                LocalDate.now(),
                LocalDate.now().plusYears(1));
        try {
            return restClientTarifas.post()
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
        } catch (RestClientResponseException ex) {
            // El servicio remoto devolvió una respuesta de error (4xx o 5xx)
            // logger.warn("Error al crear tarifa remota: {} - {}",
            // ex.getStatusCode().value(), ex.getResponseBodyAsString());
            // Devolvemos el código que vino del remoto como HttpStatusCode
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            // Otros errores del cliente (conexión, timeouts, etc.)
            // logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    private HttpStatusCode actualizarTarifa(Camion camion, double tarifa) {
        TarifaCamionDTO dto = new TarifaCamionDTO(
                camion.getId(),
                "Tarifa para camion " + camion.getDominio(),
                tarifa,
                LocalDate.now(),
                LocalDate.now().plusYears(1));
        try {
            return restClientTarifas.put()
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
        } catch (RestClientResponseException ex) {
            // El servicio remoto devolvió una respuesta de error (4xx o 5xx)
            // logger.warn("Error al actualizar tarifa remota: {} - {}",
            // ex.getStatusCode().value(), ex.getResponseBodyAsString());
            // Devolvemos el código que vino del remoto como HttpStatusCode
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            // Otros errores del cliente (conexión, timeouts, etc.)
            // logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    private HttpStatusCode borrarTarifa(Camion camion) {
        try {
            return restClientTarifas.delete()
                    .uri("/camion/{id}", camion.getId())
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
        } catch (RestClientResponseException ex) {
            // logger.warn("Error al borrar tarifa remota: {} - {}",
            // ex.getStatusCode().value(), ex.getResponseBodyAsString());
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            // logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    public CamionDTO updateEstado(UUID id, EstadoCamionUpdateDTO estado) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id));
        try {
            EstadoCamion nuevoEstado = EstadoCamion.valueOf(estado.getEstado().toUpperCase());
            camion.setEstado(nuevoEstado);
            Camion updatedCamion = camionRepository.save(camion);
            return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado de camion invalido: " + estado.getEstado());
        }
    }

    public CamionDTO asignarATramo(UUID id, double volumen, double peso) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id));
        if (camion.getEstado() != EstadoCamion.DISPONIBLE) {
            throw new IllegalStateException("El camion no esta disponible para asignar a un tramo.");
        }
        if (camion.getCapacidadVolumen() < volumen || camion.getCapacidadPeso() < peso) {
            throw new IllegalArgumentException("El camion no tiene la capacidad suficiente para el tramo.");
        }
        camion.setEstado(EstadoCamion.OCUPADO);
        Camion updatedCamion = camionRepository.save(camion);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public CamionDTO liberarDeTramo(UUID id) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id));
        if (camion.getEstado() != EstadoCamion.OCUPADO) {
            throw new IllegalStateException("El camion no esta ocupado y no puede ser liberado.");
        }
        camion.setEstado(EstadoCamion.DISPONIBLE);
        Camion updatedCamion = camionRepository.save(camion);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }
}
