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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.EntityNotFoundException;
import back.rutas.DTOs.DistanciaDTO;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.TramoRepository;

@Service
public class TramoService {

    private static final Logger log = LoggerFactory.getLogger(TramoService.class);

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
        log.info("Buscando tramo con ID: {}", id);
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontro tramo con ese id"));
        log.info("Tramo encontrado: {}, Estado: {}, Orden: {}", id, tramo.getEstado(), tramo.getOrden());
        return TramoMapper.INSTANCE.toDetalleDTO(tramo);
    }

    public Tramo save(@NonNull Tramo tramo) {
        log.debug("Guardando tramo orden {} de ruta {}", tramo.getOrden(), tramo.getRuta().getId());
        Tramo saved = tramoRepository.save(tramo);
        log.debug("Tramo guardado con ID: {}", saved.getId());
        return saved;
    }

    public Tramo crearTramo(Punto origen, Punto destino) {
        log.debug("Creando tramo entre {} y {}", origen.getDescripcion(), destino.getDescripcion());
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

        log.debug("Tramo creado: {} km, {} min, Tipo: {}", distancia.getKilometros(), distancia.getDuracion(), tipo);
        return tramo;
    }

    public void deleteById(@NonNull UUID id) {
        log.info("Eliminando tramo con ID: {}", id);
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontro tramo con ese id"));
        tramoRepository.delete(tramo);
        log.info("Tramo eliminado exitosamente: {}", id);
    }

    // no lo guarda porque los tramos cuando se crean se agregan a una ruta, y si no
    // pasa la validacion se debe descartar sin persistir
    // lo guarda el rutaService luego de que pase las validaciones
    public Tramo createTramo(TramoPostDTO dto) {
        log.debug("Creando tramo orden {} de tipo {}", dto.getOrden(), dto.getTipo());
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

        log.debug("Tramo creado: distancia {} km, tiempo estimado {} min", distancia.getKilometros(), distancia.getDuracion());
        return tramo;
    }

    public TramoGetDTO asignarCamionToTramo(@NonNull UUID id, @NonNull TramoCamionPatchDTO dto) {
        log.info("Asignando camión {} al tramo {}", dto.getCamionId(), id);
        Tramo tramo = tramoRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro tramo con ese id"));

        // Verificar si el camion existe en el servicio de rutas
        double[] dimensiones = contenedorService.obtenerDimensionesContenedor(tramo.getRuta().getSolicitudId());
        double volumen = dimensiones[0];
        double peso = dimensiones[1];
        log.debug("Dimensiones del contenedor - Volumen: {} m³, Peso: {} kg", volumen, peso);

        try {
            ResponseEntity<CamionDTO> response = restClientCamiones.patch()
                    .uri("/api/camiones/{id}/asignacion?volumen=" + volumen + "&peso=" + peso, dto.getCamionId())
                    .retrieve()
                    .toEntity(CamionDTO.class);
            if (response.getBody() == null)
                throw new EntityNotFoundException("No se encontro camion con ese id");
            log.debug("Camión validado y asignado en el servicio de camiones");
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                log.error("Camión no encontrado: {}", dto.getCamionId());
                throw new EntityNotFoundException("No se encontro camion con ese id");
            }
            if (e.getStatusCode().isSameCodeAs(HttpStatus.BAD_REQUEST)) {
                log.error("No se puede asignar el camión {}: {}", dto.getCamionId(), e.getMessage());
                throw new IllegalArgumentException("No se puede asignar el camion: " + e.getMessage());
            }
            log.error("Error al comunicarse con el servicio de camiones: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        } catch (RestClientException e) {
            log.error("Error de conexión con el servicio de camiones: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        }

        tramo.setCamionId(dto.getCamionId());
        tramo.setEstado(EstadoTramo.ASIGNADO);
        tramo = tramoRepository.save(tramo);
        log.info("Camión {} asignado exitosamente al tramo {}", dto.getCamionId(), id);
        return TramoMapper.INSTANCE.toDTO(tramo);
    }

    public TramoGetDTO iniciarTramo(@NonNull UUID id, UUID transportistaId) {
        log.info("Iniciando tramo {} por transportista {}", id, transportistaId);

        Tramo tramo = validarTransportistaEnTramo(transportistaId, id);

        tramo.iniciarTramo(LocalDateTime.now(), EstadoTramo.INICIADO);

        // registrar salida del contenedor del deposito origen
        if (tramo.getDepositoOrigenId() != null) {
            log.debug("Registrando salida del contenedor del depósito origen: {}", tramo.getDepositoOrigenId());
            ContenedorResumenDTO contenedor = contenedorService
                    .getContenedorResumenBySolicitudId(tramo.getRuta().getSolicitudId());
            UUID contenedorId = contenedor.getId();
            try {
                restClientDepositos.patch()
                        .uri("/{id}/contenedores/{contenedorId}/salida", tramo.getDepositoOrigenId(), contenedorId)
                        .retrieve()
                        .toBodilessEntity();
                log.debug("Salida del contenedor {} registrada en depósito {}", contenedorId, tramo.getDepositoOrigenId());
            } catch (RestClientResponseException e) {
                if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    log.error("Recurso no encontrado al registrar salida del contenedor: {}", e.getMessage());
                    throw new EntityNotFoundException("No se encontro el recurso: " + e.getMessage());
                }
                log.error("Error al comunicarse con el servicio de depositos: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            } catch (RestClientException e) {
                log.error("Error de conexión con el servicio de depositos: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            }
        }

        tramo = tramoRepository.save(tramo);
        eventPublisher.publishEvent(new TramoCambioEstadoEvent(tramo));
        log.info("Tramo {} iniciado exitosamente", id);
        return TramoMapper.INSTANCE.toDTO(tramo);
    }

    public TramoGetDTO finalizarTramo(@NonNull UUID id, UUID transportistaId) {
        log.info("Finalizando tramo {} por transportista {}", id, transportistaId);

        Tramo tramo = validarTransportistaEnTramo(transportistaId, id);

        tramo.finalizarTramo(LocalDateTime.now(), EstadoTramo.FINALIZADO);

        // registrar ingreso del contenedor al deposito destino
        if (tramo.getDepositoDestinoId() != null) {
            log.debug("Registrando ingreso del contenedor al depósito destino: {}", tramo.getDepositoDestinoId());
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
                log.debug("Ingreso del contenedor {} registrado en depósito {}", contenedorId, tramo.getDepositoDestinoId());
            } catch (RestClientResponseException e) {
                if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    log.error("Recurso no encontrado al registrar ingreso del contenedor: {}", e.getMessage());
                    throw new EntityNotFoundException("No se encontro el recurso: " + e.getMessage());
                }
                log.error("Error al comunicarse con el servicio de depositos: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            } catch (RestClientException e) {
                log.error("Error de conexión con el servicio de depositos: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de depositos: " + e.getMessage());
            }
        }

        // Liberar camion
        log.debug("Liberando camión: {}", tramo.getCamionId());
        try {
            restClientCamiones.patch()
                    .uri("/api/camiones/{id}/fin-tramo", tramo.getCamionId())
                    .retrieve()
                    .toEntity(CamionDTO.class);
            log.debug("Camión {} liberado exitosamente", tramo.getCamionId());
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                log.error("Camión no encontrado para liberar: {}", tramo.getCamionId());
                throw new EntityNotFoundException("No se encontro camion para liberar con ese id");
            }
            log.error("Error al comunicarse con el servicio de camiones: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        } catch (RestClientException e) {
            log.error("Error de conexión con el servicio de camiones: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de camiones: " + e.getMessage());
        }

        Tramo tramoGuardado = tramoRepository.save(tramo);
        eventPublisher.publishEvent(new TramoCambioEstadoEvent(tramoGuardado));
        log.info("Tramo {} finalizado exitosamente", id);
        return TramoMapper.INSTANCE.toDTO(tramoGuardado);
    }

    private Tramo validarTransportistaEnTramo(UUID transportistaId, UUID idTramo) {
        log.debug("Validando transportista {} para tramo {}", transportistaId, idTramo);
        Tramo tramo = tramoRepository.findById(idTramo).orElseThrow(
                () -> new EntityNotFoundException("No se encontro tramo con ese id"));

        ResponseEntity<List<CamionDTO>> response = restClientCamiones.get()
                .uri("/api/transportistas/{id}/camiones", transportistaId)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {
                });

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Error al obtener camiones del transportista {}: {}", transportistaId, response.getStatusCode());
            throw new IllegalStateException(
                    "Error al comunicarse con el servicio de camiones: " + response.getStatusCode());
        }

        List<CamionDTO> camion = response.getBody();

        for (CamionDTO c : camion) {
            if (c.getId().equals(tramo.getCamionId())) {
                log.debug("Transportista validado exitosamente para el tramo");
                return tramo;
            }
        }

        log.error("El transportista {} no está asignado al camión {} de este tramo", transportistaId, tramo.getCamionId());
        throw new IllegalStateException(
                "El transportista no esta asignado al camion de este tramo");
    }

    public List<TramoGetDTO> findTramoByTransportista(UUID transportistaId) {
        log.info("Buscando tramos del transportista: {}", transportistaId);

        ResponseEntity<List<CamionDTO>> response = restClientCamiones
                .get()
                .uri("/api/transportistas/{id}/camiones", transportistaId)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {
                });

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Error al obtener camiones del transportista {}: {}", transportistaId, response.getStatusCode());
            throw new IllegalStateException(
                    "Error al comunicarse con el servicio de camiones: " + response.getStatusCode());
        }

        List<CamionDTO> camiones = response.getBody();

        if (camiones == null || camiones.isEmpty()) {
            log.info("No se encontraron camiones para el transportista: {}", transportistaId);
            return List.of();
        }

        List<UUID> camionIds = camiones.stream()
                .map(CamionDTO::getId)
                .toList();

        List<Tramo> tramos = tramoRepository.findByCamionIdIn(camionIds);
        log.info("Se encontraron {} tramos para el transportista {}", tramos.size(), transportistaId);
        return TramoMapper.INSTANCE.toDTO(tramos);
    }

}
