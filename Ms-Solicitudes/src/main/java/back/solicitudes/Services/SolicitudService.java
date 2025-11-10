package back.solicitudes.Services;

import back.solicitudes.DTOs.rutas.RutaGetDTO;
import back.solicitudes.DTOs.rutas.RutaPostDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import back.solicitudes.DTOs.contenedor.ContenedorCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDTO;
import back.solicitudes.DTOs.solicitud.*;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Mappers.EstadoSolicitudHistorialMapper;
import back.solicitudes.Mappers.SolicitudMapper;
import back.solicitudes.Models.*;
import back.solicitudes.Repositories.SolicitudRepository;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.query.NativeQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SolicitudService {

    private static final Logger log = LoggerFactory.getLogger(SolicitudService.class);
    @Autowired
    private SolicitudRepository solicitudRepository;
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private ContenedorService contenedorService;
    @Autowired
    private EstadoSolicitudHistorialService estadoSolicitudHistorialService;

    private final RestClient restClient;

    @Autowired
    public SolicitudService(RestClient.Builder restClientBuilder,
                            @Value("${rutas-service.url}") String rutasServiceUrl) {
        this.restClient = restClientBuilder.baseUrl(rutasServiceUrl).build();
    }

    public List<SolicitudDTO> findAll() {
        return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitudRepository.findAll());
    }

    public SolicitudDetalleDTO findById(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada con id: " + id));
        return SolicitudMapper.INSTANCE.toDetalleDTO(solicitud);
    }

    @Transactional
    public SolicitudDTO createSolicitud(SolicitudCreacionDTO dto) {
        Cliente cliente = validateClienteExists(dto.getClienteId());
        Solicitud solicitud = SolicitudMapper.INSTANCE.toEntity(dto);

        solicitud.setCliente(cliente);
        solicitud.setFechaSolicitud(LocalDateTime.now());
        solicitud.setEstado(EstadoSolicitudEnum.BORRADOR);
        solicitud.setNumeroSerial(UUID.randomUUID());
        Solicitud saved = solicitudRepository.save(solicitud);

        RutaPostDTO rutaPost = new RutaPostDTO(
                saved.getId().toString(),
                dto.getOrigenDireccion(),
                dto.getDestinoDireccion(),
                dto.getOrigenLat(),
                dto.getOrigenLng(),
                dto.getDestinoLat(),
                dto.getDestinoLng()
        );

        try {
            // Llamamos a POST /api/rutas (del RutaController)
            log.info("Llamando a Ms-Rutas POST /api/rutas para solicitud: " + saved.getId());
            RutaGetDTO rutaRespuesta = restClient.post()
                    .uri("/api/rutas")
                    .body(rutaPost)
                    .retrieve()
                    .body(RutaGetDTO.class);

            // Guardamos los datos de la respuesta en nuestra Solicitud
            if (rutaRespuesta != null) {
                log.info("Ruta creada en Ms-Rutas con ID: " + rutaRespuesta.getId());
                saved.setRutaId(rutaRespuesta.getId());
                if (rutaRespuesta.getCostoEstimado() != null) {
                    saved.setCostoEstimado(rutaRespuesta.getCostoEstimado().doubleValue());
                }
                saved.setTiempoEstimadoMin(rutaRespuesta.getTiempoEstimado());
            }

        } catch (Exception e) {
            log.error("Error al crear la ruta tentativa en Ms-Rutas: " + e.getMessage());
            // Manejar el error, ¿quizás devolver null o lanzar una excepción?
            // Por ahora, continuamos sin la ruta.
        }

        Contenedor contenedor = contenedorService.createContenedor(new ContenedorCreacionDTO(
                saved,
                dto.getPesoContenedor(),
                dto.getVolumenContenedor()));
        saved.setContenedor(contenedor);

        EstadoSolicitudHistorial historial = estadoSolicitudHistorialService.save(
                new EstadoSolicitudHistorialCreacionDTO(
                        solicitud,
                        EstadoSolicitudEnum.BORRADOR
                )
        );
        saved.setHistorialEstados(new ArrayList<>(List.of(historial)));

        Solicitud finalSaved = solicitudRepository.save(saved);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(finalSaved);
    }

    @Transactional
    public SolicitudDTO update(UUID id, SolicitudActualizacionDTO solicitudDetails) {
        Solicitud solicitud = solicitudRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada con id: " + id));

        Cliente cliente = validateClienteExists(solicitudDetails.getClienteId());
        solicitud.setCliente(cliente);
        solicitud.setDestinoLat(solicitudDetails.getDestinoLat());
        solicitud.setDestinoLng(solicitudDetails.getDestinoLng());
        solicitud.setOrigenLat(solicitudDetails.getOrigenLat());
        solicitud.setOrigenLng(solicitudDetails.getOrigenLng());
        solicitud.setDestinoDireccion(solicitudDetails.getDestinoDireccion());
        solicitud.setOrigenDireccion( solicitudDetails.getOrigenDireccion());
        return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitudRepository.save(solicitud));
    }

    @Transactional
    public SolicitudDTO partialUpdate(UUID id, SolicitudActualizacionParcialDTO solicitudDetails) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada con id: " + id));

        if (solicitudDetails.getClienteId() != null) {
            Cliente cliente = validateClienteExists(solicitudDetails.getClienteId());
            solicitud.setCliente(cliente);
        }
        if (solicitudDetails.getDestinoLat() != null) {
            solicitud.setDestinoLat(solicitudDetails.getDestinoLat());
        }
        if (solicitudDetails.getDestinoLng() != null) {
            solicitud.setDestinoLng(solicitudDetails.getDestinoLng());
        }
        if (solicitudDetails.getOrigenLat() != null) {
            solicitud.setOrigenLat(solicitudDetails.getOrigenLat());
        }
        if (solicitudDetails.getOrigenLng() != null) {
            solicitud.setOrigenLng(solicitudDetails.getOrigenLng());
        }
        if (solicitudDetails.getDestinoDireccion() != null) {
            solicitud.setDestinoDireccion(solicitudDetails.getDestinoDireccion());
        }
        if (solicitudDetails.getOrigenDireccion() != null) {
            solicitud.setOrigenDireccion(solicitudDetails.getOrigenDireccion());
        }
        return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitudRepository.save(solicitud));
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!solicitudRepository.existsById(id)) {
            throw new EntityNotFoundException("Solicitud no encontrada con id: " + id);
        }
        solicitudRepository.deleteById(id);
    }


    public String[] getSeguimientoBySolicitudId(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Solicitud no encontrada con id: " + id)
        );
        log.warn(solicitud.toString());
        return null;
    }

    public ContenedorDTO getContenedoresBySolicitudId(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada con id: " + id));
        return ContenedorMapper.INSTANCE.toContenedorDTO(solicitud.getContenedor());
    }

    public Map<String, Object> getRutasBySolicitudId(UUID id) {
        Solicitud solicitud = findSolicitudById(id);
        if (solicitud.getRutaId() == null) {
            log.warn("Esta solicitud aún no tiene una ruta asignada.");
            return null;
        }

        try {
            log.info("Llamando a Ms-Rutas GET /api/rutas/" + solicitud.getRutaId());
            // Llamamos a GET /api/rutas/{id} (del RutaController)
            // Usamos Map.class para una respuesta genérica, ya que RutaDetalleGetDTO es muy complejo
            Map<String, Object> rutaRespuesta = restClient.get()
                    .uri("/api/rutas/" + solicitud.getRutaId().toString())
                    .retrieve()
                    .body(Map.class);

            return rutaRespuesta;

        } catch (Exception e) {
            log.error("Error al obtener la ruta " + solicitud.getRutaId() + " de Ms-Rutas: " + e.getMessage());
            throw new RuntimeException("Error al comunicarse con el servicio de Rutas");
        }
    }

    public SolicitudDTO updateState(UUID id, String estadoUpdate) {
        // (Tu lógica existente aquí... sin cambios)
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Solicitud no encontrada con id: " + id)
        );

        try {
            EstadoSolicitudEnum nuevoEstado = EstadoSolicitudEnum.valueOf(estadoUpdate.toUpperCase());
            solicitud.setEstado(nuevoEstado);
            return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitudRepository.save(solicitud));

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado no válido: " + estadoUpdate);
        }
    }

    public SolicitudDTO updateRuta(UUID id, UUID rutaUpdate) {
        Solicitud solicitud = findSolicitudById(id);
        solicitud.setRutaId(rutaUpdate);

        // (Lógica opcional: podrías llamar a GET /api/rutas/{rutaUpdate}
        // para obtener el costo y tiempo y actualizarlos también)

        Solicitud saved = solicitudRepository.save(solicitud);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(saved);
    }

    public SolicitudDTO updateCostosFinales(UUID id, Map<String, Object> costosFinalesUpdate) {
        // Implementación pendiente
        return null;
    }

    // Nota de Emanuel: Devuelve lo mismo que rutas, que deberia devolver exactamente ruta tentativa?
    public Map<String, Object> getRutasTentativasBySolicitudId(UUID id) {
        log.warn("La ruta tentativa se crea ahora durante la creación de la solicitud. Obteniendo ruta existente...");
        return getRutasBySolicitudId(id);
    }

    public List<EstadoSolicitudHistorialDTO> getHistorialBySolicitudId(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Solicitud no encontrada con id: " + id)
        );
        return EstadoSolicitudHistorialMapper.INSTANCE.toDTOList(solicitud.getHistorialEstados());
    }

    public Solicitud findSolicitudById(UUID id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada con id: " + id));
    }

    private Cliente validateClienteExists(UUID clienteId) {
        return clienteService.findClienteById(clienteId);
    }
}