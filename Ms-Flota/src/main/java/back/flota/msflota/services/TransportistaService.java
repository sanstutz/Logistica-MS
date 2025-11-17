package back.flota.msflota.services;

import back.flota.msflota.DTOs.Tramos.TramoDTO;
import back.flota.msflota.DTOs.camion.CamionSimpleDTO;
import back.flota.msflota.DTOs.transportista.*;
import back.flota.msflota.Mappers.CamionMapper;
import back.flota.msflota.Mappers.TransportistaMapper;
import back.flota.msflota.models.Transportista;
import back.flota.msflota.repositories.TransportistaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TransportistaService {
    private static final Logger logger = LoggerFactory.getLogger(TransportistaService.class);

    @Autowired
    private TransportistaRepository transportistaRepository;

    @Autowired
    private RestClient restClientRutas;

    public List<TransportistaDTO> findAll() {
        logger.info("Buscando todos los transportistas");
        List<Transportista> transportistas = transportistaRepository.findAll();
        logger.info("Se encontraron {} transportistas", transportistas.size());
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(transportistas);
    }

    public TransportistaDetalleDTO findById(UUID id) {
        logger.info("Buscando transportista con ID: {}", id);
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el transportista con el ID: {}", id);
                    return new EntityNotFoundException("No se encontro el transportista con el Id: " + id);
                }
        );
        logger.info("Transportista encontrado: {}", id);
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDetalleDTO(transportista);
    }

    public TransportistaDTO save(TransportistaCreateDTO dto) {
        logger.info("Creando nuevo transportista con DNI: {}", dto.getDni());
        Transportista transportista = TransportistaMapper.INSTANCE.transportistaCreacionDTOToTransportista(dto);
        Transportista savedTransportista = transportistaRepository.save(transportista);
        logger.info("Transportista creado exitosamente con ID: {}", savedTransportista.getId());
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(savedTransportista);
    }

    public TransportistaDTO partialUpdate(UUID id, TransportistaParcialUpdateDTO transportistaDetails) {
        logger.info("Actualizando parcialmente transportista con ID: {}", id);
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el transportista con el ID: {} para actualización parcial", id);
                    return new EntityNotFoundException("No se encontro el transportista con el Id: " + id);
                }
        );
        if (transportistaDetails.getNombre() != null) {
            logger.debug("Actualizando nombre del transportista ID: {}", id);
            transportista.setNombre(transportistaDetails.getNombre());
        }
        if (transportistaDetails.getApellido() != null) {
            logger.debug("Actualizando apellido del transportista ID: {}", id);
            transportista.setApellido(transportistaDetails.getApellido());
        }
        if (transportistaDetails.getDni() != null) {
            logger.debug("Actualizando DNI del transportista ID: {}", id);
            transportista.setDni(transportistaDetails.getDni());
        }
        if (transportistaDetails.getTelefono() != null) {
            logger.debug("Actualizando teléfono del transportista ID: {}", id);
            transportista.setTelefono(transportistaDetails.getTelefono());
        }
        if (transportistaDetails.getEmail() != null) {
            logger.debug("Actualizando email del transportista ID: {}", id);
            transportista.setEmail(transportistaDetails.getEmail());
        }
        Transportista updatedTransportista = transportistaRepository.save(transportista);
        logger.info("Transportista actualizado parcialmente exitosamente con ID: {}", id);
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(updatedTransportista);
    }

    public TransportistaDTO update(UUID id, TransportistaUpdateDTO transportistaDetails) {
        logger.info("Actualizando completamente transportista con ID: {}", id);
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el transportista con el ID: {} para actualización completa", id);
                    return new EntityNotFoundException("No se encontro el transportista con el Id: " + id);
                }
        );
        transportista.setNombre(transportistaDetails.getNombre());
        transportista.setApellido(transportistaDetails.getApellido());
        transportista.setDni(transportistaDetails.getDni());
        transportista.setTelefono(transportistaDetails.getTelefono());
        transportista.setEmail(transportistaDetails.getEmail());
        Transportista updatedTransportista = transportistaRepository.save(transportista);
        logger.info("Transportista actualizado completamente exitosamente con ID: {}", id);
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(updatedTransportista);
    }

    public List<CamionSimpleDTO> getCamionesByTransportistaId(UUID transportistaId) {
        logger.info("Obteniendo camiones del transportista con ID: {}", transportistaId);
        Transportista transportista = transportistaRepository.findById(transportistaId).
        orElseThrow(
                () -> {
                    logger.error("No se encontró el transportista con el ID: {} al buscar sus camiones", transportistaId);
                    return new EntityNotFoundException("No se encontro el transportista con el Id: " + transportistaId);
                }
        );
        logger.info("Se encontraron {} camiones para el transportista ID: {}", transportista.getCamiones().size(), transportistaId);
        return CamionMapper.INSTANCE.camionToCamionSimpleDTO(transportista.getCamiones());
    }


    public List<TramoDTO> getTramosByTransportista(UUID transportistaId) {
        logger.info("Obteniendo tramos del transportista con ID: {} desde servicio externo", transportistaId);

        ResponseEntity<List<TramoDTO>> response = restClientRutas
                .get()
                .uri("/api/tramos/transportista/{id}", transportistaId)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        logger.info("Respuesta recibida del servicio de rutas para transportista ID: {}, cantidad de tramos: {}",
                    transportistaId, response.getBody() != null ? response.getBody().size() : 0);
        return response.getBody();
    }


    public void updateTramoInicio(UUID transportistaId, UUID tramoId) {
        logger.info("Actualizando inicio de tramo ID: {} para transportista ID: {}", tramoId, transportistaId);
        Map<String, UUID> requestBody = Map.of("id", transportistaId);

        restClientRutas
                .patch()
                .uri("/api/tramos/{id}/inicio", tramoId)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
        logger.info("Inicio de tramo actualizado exitosamente - Tramo ID: {}, Transportista ID: {}", tramoId, transportistaId);
    }

    public void updateTramoFin(UUID transportistaId, UUID tramoId) {
        logger.info("Actualizando fin de tramo ID: {} para transportista ID: {}", tramoId, transportistaId);
        Map<String, UUID> requestBody = Map.of("id", transportistaId);

        restClientRutas
                .patch()
                .uri("/api/tramos/{id}/fin", tramoId)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
        logger.info("Fin de tramo actualizado exitosamente - Tramo ID: {}, Transportista ID: {}", tramoId, transportistaId);
    }


    public void deleteById(UUID id) {
        logger.info("Eliminando transportista con ID: {}", id);
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el transportista con el ID: {} para eliminar", id);
                    return new EntityNotFoundException("No se encontro el transportista con el Id: " + id);
                }
        );
        transportistaRepository.delete(transportista);
        logger.info("Transportista eliminado exitosamente con ID: {}", id);
    }

    public Transportista findTransportistaById(UUID id) {
        logger.debug("Buscando entidad Transportista con ID: {}", id);
        return transportistaRepository.findById(id).orElseThrow(
                () -> {
                    logger.error("No se encontró el transportista con el ID: {}", id);
                    return new EntityNotFoundException("No se encontro el transportista con el Id: " + id);
                }
        );
    }
}
