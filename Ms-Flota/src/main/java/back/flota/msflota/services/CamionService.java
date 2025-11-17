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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CamionService {
    private static final Logger logger = LoggerFactory.getLogger(CamionService.class);

    @Autowired
    private CamionRepository camionRepository;

    @Autowired
    private TransportistaService transportistaService;

    @Autowired
    private RestClient restClientTarifas;

    public List<CamionDTO> findAll() {
        logger.info("Buscando todos los camiones");
        List<Camion> camiones = camionRepository.findAll();
        logger.info("Se encontraron {} camiones", camiones.size());
        return CamionMapper.INSTANCE.camionToCamionDTO(camiones);
    }

    public List<CamionDTO> findDisponibles() {
        logger.info("Buscando camiones disponibles");
        List<Camion> camiones = camionRepository.findByEstado(EstadoCamion.DISPONIBLE);
        logger.info("Se encontraron {} camiones disponibles", camiones.size());
        return CamionMapper.INSTANCE.camionToCamionDTO(camiones);
    }

    public CamionDetalleDTO findById(UUID id) {
        logger.info("Buscando camion con ID: {}", id);
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el camion con el ID: {}", id);
                    return new EntityNotFoundException("No se encontro el camion con el Id: " + id);
                });
        logger.info("Camion encontrado: {}", id);
        return CamionMapper.INSTANCE.camionToCamionDetalleDTO(camion);
    }

    public CamionDTO save(CamionCreateDTO dto) {
        logger.info("Creando nuevo camion con dominio: {}", dto.getDominio());
        Camion camion = CamionMapper.INSTANCE.camionCreacionDTOToCamion(dto);

        if (camion.getAnio() >= LocalDate.now().getYear()) {
            logger.error("Validación fallida: El año del camion {} no puede ser mayor o igual al año actual", camion.getAnio());
            throw new IllegalArgumentException("El año del camion no puede ser mayor o igual al año actual.");
        }

        logger.debug("Asociando camion con transportista ID: {}", dto.getTransportistaId());
        Transportista transportista = transportistaService.findTransportistaById(dto.getTransportistaId());
        camion.setTransportista(transportista);
        camion.setEstado(EstadoCamion.DISPONIBLE);

        Camion savedCamion = camionRepository.save(camion);
        logger.info("Camion guardado con ID: {}", savedCamion.getId());

        // esto tiene que ir despues de guardar el camion para tener el ID
        logger.debug("Creando tarifa para el camion ID: {}", savedCamion.getId());
        HttpStatusCode status = crearTarifa(camion, dto.getCostoBaseKm());
        if (!status.is2xxSuccessful()) {
            logger.error("Error al crear tarifa para camion ID: {}, eliminando camion", savedCamion.getId());
            camionRepository.deleteById(savedCamion.getId()); // no guardar camiones sin tarifa
            throw new RuntimeException( "Error al crear la tarifa remota para el camion");
        }
        logger.info("Camion creado exitosamente con ID: {}", savedCamion.getId());

        return CamionMapper.INSTANCE.camionToCamionDTO(savedCamion);
    }

    public CamionDTO update(UUID id, CamionCreateDTO camionDetails) {
        logger.info("Actualizando completamente camion con ID: {}", id);
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el camion con el ID: {} para actualización completa", id);
                    return new EntityNotFoundException("No se encontro el camion con el Id: " + id);
                });

        if (camionDetails.getCostoBaseKm() != camion.getCostoBaseKm()) {
            logger.debug("Actualizando tarifa del camion ID: {}", id);
            HttpStatusCode status = actualizarTarifa(camion, camionDetails.getCostoBaseKm());
            if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
                logger.warn("Tarifa no encontrada para camion ID: {}, creando nueva tarifa", id);
                status = crearTarifa(camion, camionDetails.getCostoBaseKm());
            }
            if (!status.is2xxSuccessful()) {
                logger.error("Error al actualizar tarifa para camion ID: {}", id);
                throw new RuntimeException("Error al actualizar la tarifa remota para el camion.");
            }
        }

        logger.debug("Asociando camion ID: {} con transportista ID: {}", id, camionDetails.getTransportistaId());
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
        logger.info("Camion actualizado completamente exitosamente con ID: {}", id);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public CamionDTO partialUpdate(UUID id, CamionPartialUpdateDTO camionDetails) {
        logger.info("Actualizando parcialmente camion con ID: {}", id);
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el camion con el ID: {} para actualización parcial", id);
                    return new EntityNotFoundException("No se encontro el camion con el Id: " + id);
                });

        if (camionDetails.getTransportistaId() != null) {
            logger.debug("Actualizando transportista del camion ID: {}", id);
            Transportista transportista = transportistaService
                    .findTransportistaById(camionDetails.getTransportistaId());
            camion.setTransportista(transportista);
        }

        if (camionDetails.getDominio() != null) {
            logger.debug("Actualizando dominio del camion ID: {}", id);
            camion.setDominio(camionDetails.getDominio());
        }
        if (camionDetails.getMarca() != null) {
            logger.debug("Actualizando marca del camion ID: {}", id);
            camion.setMarca(camionDetails.getMarca());
        }
        if (camionDetails.getModelo() != null) {
            logger.debug("Actualizando modelo del camion ID: {}", id);
            camion.setModelo(camionDetails.getModelo());
        }
        if (camionDetails.getCapacidadPeso() != null) {
            logger.debug("Actualizando capacidad de peso del camion ID: {}", id);
            camion.setCapacidadPeso(camionDetails.getCapacidadPeso());
        }
        if (camionDetails.getCapacidadVolumen() != null) {
            logger.debug("Actualizando capacidad de volumen del camion ID: {}", id);
            camion.setCapacidadVolumen(camionDetails.getCapacidadVolumen());
        }
        if (camionDetails.getAnio() != null) {
            logger.debug("Actualizando año del camion ID: {}", id);
            camion.setAnio(camionDetails.getAnio());
        }
        if (camionDetails.getConsumoPromedioLitro() != null) {
            logger.debug("Actualizando consumo promedio del camion ID: {}", id);
            camion.setConsumoPromedioLitro(camionDetails.getConsumoPromedioLitro());
        }
        if (camionDetails.getCostoBaseKm() != null) {
            if (camionDetails.getCostoBaseKm() != camion.getCostoBaseKm()) {
                logger.debug("Actualizando tarifa del camion ID: {}", id);
                HttpStatusCode status = actualizarTarifa(camion, camionDetails.getCostoBaseKm());
                if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    logger.warn("Tarifa no encontrada para camion ID: {}, creando nueva tarifa", id);
                    status = crearTarifa(camion, camionDetails.getCostoBaseKm());
                }
                if (!status.is2xxSuccessful()) {
                    logger.error("Error al actualizar tarifa para camion ID: {}", id);
                    throw new RuntimeException("Error al actualizar la tarifa remota para el camion.");
                }
            }
            camion.setCostoBaseKm(camionDetails.getCostoBaseKm());
        }

        Camion updatedCamion = camionRepository.save(camion);
        logger.info("Camion actualizado parcialmente exitosamente con ID: {}", id);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public void deleteById(UUID id) {
        logger.info("Eliminando camion con ID: {}", id);
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el camion con el ID: {} para eliminar", id);
                    return new EntityNotFoundException("No se encontro el camion con el Id: " + id);
                });
        logger.debug("Borrando tarifa del camion ID: {}", id);
        HttpStatusCode status = borrarTarifa(camion);
        if (!status.is2xxSuccessful()) {
            logger.warn("No se pudo borrar la tarifa remota del camion ID: {}", id);

        }
        camionRepository.delete(camion);
        logger.info("Camion eliminado exitosamente con ID: {}", id);
    }

    private HttpStatusCode crearTarifa(Camion camion, double tarifa) {
        logger.debug("Creando tarifa en servicio externo para camion ID: {}, tarifa: {}", camion.getId(), tarifa);
        TarifaCamionDTO dto = new TarifaCamionDTO(
                camion.getId(),
                "Tarifa para camion " + camion.getDominio(),
                tarifa,
                LocalDate.now(),
                LocalDate.now().plusYears(1));
        try {
            HttpStatusCode status = restClientTarifas.post()
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            logger.debug("Tarifa creada exitosamente para camion ID: {}, status: {}", camion.getId(), status);
            return status;
        } catch (RestClientResponseException ex) {
            // El servicio remoto devolvió una respuesta de error (4xx o 5xx)
            logger.warn("Error al crear tarifa remota: {} - {}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
            // Devolvemos el código que vino del remoto como HttpStatusCode
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            // Otros errores del cliente (conexión, timeouts, etc.)
            logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    private HttpStatusCode actualizarTarifa(Camion camion, double tarifa) {
        logger.debug("Actualizando tarifa en servicio externo para camion ID: {}, nueva tarifa: {}", camion.getId(), tarifa);
        TarifaCamionDTO dto = new TarifaCamionDTO(
                camion.getId(),
                "Tarifa para camion " + camion.getDominio(),
                tarifa,
                LocalDate.now(),
                LocalDate.now().plusYears(1));
        try {
            HttpStatusCode status = restClientTarifas.put()
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            logger.debug("Tarifa actualizada exitosamente para camion ID: {}, status: {}", camion.getId(), status);
            return status;
        } catch (RestClientResponseException ex) {
            // El servicio remoto devolvió una respuesta de error (4xx o 5xx)
            logger.warn("Error al actualizar tarifa remota: {} - {}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
            // Devolvemos el código que vino del remoto como HttpStatusCode
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            // Otros errores del cliente (conexión, timeouts, etc.)
            logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    private HttpStatusCode borrarTarifa(Camion camion) {
        logger.debug("Borrando tarifa en servicio externo para camion ID: {}", camion.getId());
        try {
            HttpStatusCode status = restClientTarifas.delete()
                    .uri("/camion/{id}", camion.getId())
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            logger.debug("Tarifa borrada exitosamente para camion ID: {}, status: {}", camion.getId(), status);
            return status;
        } catch (RestClientResponseException ex) {
            logger.warn("Error al borrar tarifa remota: {} - {}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    public CamionDTO updateEstado(UUID id, EstadoCamionUpdateDTO estado) {
        logger.info("Actualizando estado del camion ID: {} a estado: {}", id, estado.getEstado());
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el camion con el ID: {} para actualizar estado", id);
                    return new EntityNotFoundException("No se encontro el camion con el Id: " + id);
                });
        try {
            EstadoCamion nuevoEstado = EstadoCamion.valueOf(estado.getEstado().toUpperCase());
            camion.setEstado(nuevoEstado);
            Camion updatedCamion = camionRepository.save(camion);
            logger.info("Estado actualizado exitosamente para camion ID: {} a estado: {}", id, nuevoEstado);
            return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
        } catch (IllegalArgumentException e) {
            logger.error("Estado de camion invalido: {}", estado.getEstado());
            throw new IllegalArgumentException("Estado de camion invalido: " + estado.getEstado());
        }
    }

    public CamionDTO asignarATramo(UUID id, double volumen, double peso) {
        logger.info("Asignando camion ID: {} a tramo con volumen: {} y peso: {}", id, volumen, peso);
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el camion con el ID: {} para asignar a tramo", id);
                    return new EntityNotFoundException("No se encontro el camion con el Id: " + id);
                });
        if (camion.getEstado() != EstadoCamion.DISPONIBLE) {
            logger.error("El camion ID: {} no está disponible para asignar a un tramo, estado actual: {}", id, camion.getEstado());
            throw new IllegalStateException("El camion no esta disponible para asignar a un tramo.");
        }
        if (camion.getCapacidadVolumen() < volumen || camion.getCapacidadPeso() < peso) {
            logger.error("El camion ID: {} no tiene capacidad suficiente - Requerido: volumen={}, peso={} - Disponible: volumen={}, peso={}",
                        id, volumen, peso, camion.getCapacidadVolumen(), camion.getCapacidadPeso());
            throw new IllegalArgumentException("El camion no tiene la capacidad suficiente para el tramo.");
        }
        camion.setEstado(EstadoCamion.OCUPADO);
        Camion updatedCamion = camionRepository.save(camion);
        logger.info("Camion ID: {} asignado exitosamente a tramo y marcado como OCUPADO", id);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public CamionDTO liberarDeTramo(UUID id) {
        logger.info("Liberando camion ID: {} de tramo", id);
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el camion con el ID: {} para liberar de tramo", id);
                    return new EntityNotFoundException("No se encontro el camion con el Id: " + id);
                });
        if (camion.getEstado() != EstadoCamion.OCUPADO) {
            logger.error("El camion ID: {} no está ocupado y no puede ser liberado, estado actual: {}", id, camion.getEstado());
            throw new IllegalStateException("El camion no esta ocupado y no puede ser liberado.");
        }
        camion.setEstado(EstadoCamion.DISPONIBLE);
        Camion updatedCamion = camionRepository.save(camion);
        logger.info("Camion ID: {} liberado exitosamente de tramo y marcado como DISPONIBLE", id);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }
}
