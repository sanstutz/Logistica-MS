package back.rutas.Services;

import java.time.LocalDateTime;
import java.util.*;

import back.rutas.DTOs.DistanciaGetDTO;
import back.rutas.DTOs.Punto;
import back.rutas.DTOs.Camiones.CamionDTO;
import back.rutas.DTOs.Contenedores.ContenedorEnDepositoDTO;
import back.rutas.DTOs.Solicitudes.ContenedorResumenDTO;
import back.rutas.DTOs.Tramo.TramoCamionPatchDTO;
import back.rutas.DTOs.Tramo.TramoDetalleDTO;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.DTOs.Tramo.TramoPostDTO;
import back.rutas.Events.TramoCambioEstadoEvent;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.TipoTramo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import jakarta.persistence.EntityNotFoundException;
import back.rutas.DTOs.DistanciaDTO;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.TramoRepository;

@Service
public class TramoService {
    @Autowired
    private TramoRepository tramoRepository;

    @Autowired
    private GeoService geoService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private RestClient restClientCamiones;

    @Autowired
    private RestClient restClientDepositos;

    @Autowired
    private ContenedorService contenedorService;

    public TramoDetalleDTO findById(@NonNull UUID id) throws EntityNotFoundException {
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontro tramo con ese id"));

        return TramoMapper.INSTANCE.toDetalleDTO(tramo);
    }

    public Tramo save(@NonNull Tramo tramo) {
        return tramoRepository.save(tramo);
    }

    public Tramo crearTramo(Punto origen, Punto destino) {
        DistanciaGetDTO distanciaGetDTO = new DistanciaGetDTO(
                origen.getLatitud(), origen.getLongitud(),
                destino.getLatitud(), destino.getLongitud());

        DistanciaDTO distancia = geoService.calcularDistancia(distanciaGetDTO);

        Tramo tramo = new Tramo();
        tramo.setLatitudOrigen(origen.getLatitud());
        tramo.setLongitudOrigen(origen.getLongitud());
        tramo.setLatitudDestino(destino.getLatitud());
        tramo.setLongitudDestino(destino.getLongitud());
        tramo.setDistancia(distancia.getKilometros()); // km

        LocalDateTime fechaInicioEstimada = LocalDateTime.now();
        LocalDateTime fechaFinEstimada = fechaInicioEstimada.plusMinutes(distancia.getDuracion());
        tramo.setFechaEstimadaInicio(fechaInicioEstimada);
        tramo.setFechaEstimadaFin(fechaFinEstimada);

        TipoTramo tipo = TipoTramo.DEPOSITO_DEPOSITO;
        if (origen.getDescripcion().equalsIgnoreCase("Origen"))
            tipo = TipoTramo.ORIGEN_DEPOSITO;
        else if (destino.getDescripcion().equalsIgnoreCase("Destino"))
            tipo = TipoTramo.DEPOSITO_DESTINO;
        tramo.setTipo(tipo);

        return tramo;
    }

    public void deleteById(@NonNull UUID id) {
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontro tramo con ese id"));
        tramoRepository.delete(tramo);
    }

    // no lo guarda porque los tramos cuando se crean se agregan a una ruta, y si no
    // pasa la validacion se debe descartar sin persistir
    // lo guarda el rutaService luego de que pase las validaciones
    public Tramo createTramo(TramoPostDTO dto) {
        DistanciaGetDTO distanciaGetDTO = new DistanciaGetDTO();
        distanciaGetDTO.setDestinoLat(dto.getLatitudDestino());
        distanciaGetDTO.setDestinoLon(dto.getLongitudDestino());
        distanciaGetDTO.setOrigenLat(dto.getLatitudOrigen());
        distanciaGetDTO.setOrigenLon(dto.getLongitudOrigen());

        DistanciaDTO distancia = geoService.calcularDistancia(distanciaGetDTO);

        // Construyo el tramo usando los datos del DTO
        Tramo tramo = Tramo.builder().ruta(dto.getRuta())
                .orden(dto.getOrden())
                .tipo(dto.getTipo())
                .latitudOrigen(dto.getLatitudOrigen())
                .longitudOrigen(dto.getLongitudOrigen())
                .latitudDestino(dto.getLatitudDestino())
                .longitudDestino(dto.getLongitudDestino())
                .descripcionOrigen(dto.getDescripcionOrigen())
                .descripcionDestino(dto.getDescripcionDestino())
                .distancia(distancia.getKilometros())
                .tiempoEstimado(distancia.getDuracion())
                .build();

        if (dto.getDepositoOrigenId() != null) {
            tramo.setDepositoOrigenId(dto.getDepositoOrigenId());
        }
        if (dto.getDepositoDestinoId() != null) {
            tramo.setDepositoDestinoId(dto.getDepositoDestinoId());
        }
        LocalDateTime fechaEstimadaInicio = LocalDateTime.now().plusDays(dto.getOrden() - 1);
        tramo.setFechaEstimadaInicio(fechaEstimadaInicio);
        LocalDateTime fechaEstimadaFin = fechaEstimadaInicio.plusMinutes(distancia.getDuracion());
        tramo.setFechaEstimadaFin(fechaEstimadaFin);

        tramo.setEstado(EstadoTramo.PENDIENTE);

        return tramo;
    }

    public TramoGetDTO asignarCamionToTramo(@NonNull UUID id, @NonNull TramoCamionPatchDTO dto) {
        Tramo tramo = tramoRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro tramo con ese id"));

        // Verificar si el camion existe en el servicio de rutas
        double[] dimensiones = contenedorService.obtenerDimensionesContenedor(tramo.getRuta().getSolicitudId());
        double volumen = dimensiones[0];
        double peso = dimensiones[1];
        try {
            ResponseEntity<CamionDTO> response = restClientCamiones.patch()
                    .uri("/api/camiones/{id}/asignacion?volumen=" + volumen + "&peso=" + peso, dto.getCamionId())
                    .retrieve()
                    .toEntity(CamionDTO.class);
            if (response.getBody() == null)
                throw new EntityNotFoundException("No se encontro camion con ese id");
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new EntityNotFoundException("No se encontro camion con ese id");
            }
            if (e.getStatusCode().isSameCodeAs(HttpStatus.BAD_REQUEST)) {
                throw new IllegalArgumentException("No se puede asignar el camion: " + e.getMessage());
            }
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        } catch (RestClientException e) {
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        }

        tramo.setCamionId(dto.getCamionId());
        tramo.setEstado(EstadoTramo.ASIGNADO);
        tramo = tramoRepository.save(tramo);
        return TramoMapper.INSTANCE.toDTO(tramo);
    }

    public TramoGetDTO iniciarTramo(@NonNull UUID id, UUID transportistaId) {

        Tramo tramo = validarTransportistaEnTramo(transportistaId, id);

        tramo.iniciarTramo(LocalDateTime.now(), EstadoTramo.INICIADO);

        // registrar salida del contenedor del deposito origen
        if (tramo.getDepositoOrigenId() != null) {
            ContenedorResumenDTO contenedor = contenedorService
                    .getContenedorResumenBySolicitudId(tramo.getRuta().getSolicitudId());
            UUID contenedorId = contenedor.getId();
            try {
                restClientDepositos.patch()
                        .uri("/{id}/contenedores/{contenedorId}/salida", tramo.getDepositoOrigenId(), contenedorId)
                        .retrieve()
                        .toBodilessEntity();
            } catch (RestClientResponseException e) {
                if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    throw new EntityNotFoundException("No se encontro el recurso: " + e.getMessage());
                }
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            } catch (RestClientException e) {
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            }
        }

        tramo = tramoRepository.save(tramo);
        eventPublisher.publishEvent(new TramoCambioEstadoEvent(tramo));
        return TramoMapper.INSTANCE.toDTO(tramo);
    }

    public TramoGetDTO finalizarTramo(@NonNull UUID id, UUID transportistaId) {

        Tramo tramo = validarTransportistaEnTramo(transportistaId, id);

        tramo.finalizarTramo(LocalDateTime.now(), EstadoTramo.FINALIZADO);

        // registrar ingreso del contenedor al deposito destino
        if (tramo.getDepositoDestinoId() != null) {
            ContenedorResumenDTO contenedor = contenedorService
                    .getContenedorResumenBySolicitudId(tramo.getRuta().getSolicitudId());
            UUID contenedorId = contenedor.getId();
            Tramo siguiente = tramo.getRuta().getTramos().stream()
                    .filter(t -> t.getOrden() == tramo.getOrden() + 1)
                    .findFirst()
                    .orElseThrow(() -> new EntityNotFoundException(
                            "No se encontro el siguiente tramo para el ingreso del contenedor"));
            // en teoria siempre deberia haber un tramo siguiente
            ContenedorEnDepositoDTO dto = new ContenedorEnDepositoDTO(contenedorId, tramo.getId(), siguiente.getId());
            try {
                restClientDepositos.post()
                        .uri("/{id}/contenedores/ingreso", tramo.getDepositoDestinoId())
                        .body(dto)
                        .retrieve()
                        .toBodilessEntity();
            } catch (RestClientResponseException e) {
                if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    throw new EntityNotFoundException("No se encontro el recurso: " + e.getMessage());
                }
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            } catch (RestClientException e) {
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            }
        }

        // Liberar camion
        try {
            restClientCamiones.patch()
                    .uri("/api/camiones/{id}/fin-tramo", tramo.getCamionId())
                    .retrieve()
                    .toEntity(CamionDTO.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new EntityNotFoundException("No se encontro camion para liberar con ese id");
            }
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        } catch (RestClientException e) {
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        }

        Tramo tramoGuardado = tramoRepository.save(tramo);
        eventPublisher.publishEvent(new TramoCambioEstadoEvent(tramoGuardado));
        return TramoMapper.INSTANCE.toDTO(tramoGuardado);
    }

    private Tramo validarTransportistaEnTramo(UUID transportistaId, UUID idTramo) {
        Tramo tramo = tramoRepository.findById(idTramo).orElseThrow(
                () -> new EntityNotFoundException("No se encontro tramo con ese id"));

        ResponseEntity<List<CamionDTO>> response = restClientCamiones.get()
                .uri("/api/transportistas/{id}/camiones", transportistaId)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {
                });

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException(
                    "Error al comunicarse con el servicio de camiones: " + response.getStatusCode());
        }

        List<CamionDTO> camion = response.getBody();

        for (CamionDTO c : camion) {
            if (c.getId().equals(tramo.getCamionId())) {
                return tramo;
            }
        }

        throw new IllegalStateException(
                "El transportista no esta asignado al camion de este tramo");
    }

    public List<TramoGetDTO> findTramoByTransportista(UUID transportistaId) {

        ResponseEntity<List<CamionDTO>> response = restClientCamiones
                .get()
                .uri("/api/transportistas/{id}/camiones", transportistaId)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {
                });

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException(
                    "Error al comunicarse con el servicio de camiones: " + response.getStatusCode());
        }

        List<CamionDTO> camiones = response.getBody();

        if (camiones == null || camiones.isEmpty()) {
            return List.of();
        }

        List<UUID> camionIds = camiones.stream()
                .map(CamionDTO::getId)
                .toList();

        List<Tramo> tramos = tramoRepository.findByCamionIdIn(camionIds);

        return TramoMapper.INSTANCE.toDTO(tramos);
    }

}
