package back.solicitudes.Services;

import back.solicitudes.DTOs.rutas.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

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
    @Autowired
    private RestClient restRutasService;

    public List<SolicitudDTO> findAll() {
        log.info("Obteniendo lista de todas las solicitudes");
        List<SolicitudDTO> solicitudes = SolicitudMapper.INSTANCE.toSolicitudDTO(solicitudRepository.findAll());
        log.debug("Se encontraron {} solicitudes", solicitudes.size());
        return solicitudes;
    }

    public SolicitudDetalleDTO findById(UUID id) {
        log.info("Buscando solicitud con ID: {}", id);
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Solicitud no encontrada con ID: {}", id);
                    return new EntityNotFoundException("Solicitud no encontrada con id: " + id);
                });
        log.debug("Solicitud encontrada con estado: {}", solicitud.getEstado());
        return SolicitudMapper.INSTANCE.toDetalleDTO(solicitud);
    }

    @Transactional
    public SolicitudDTO createSolicitud(SolicitudCreacionDTO dto) {
        log.info("Creando nueva solicitud para cliente ID: {}", dto.getClienteId());
        Cliente cliente = validateClienteExists(dto.getClienteId());
        Solicitud solicitud = SolicitudMapper.INSTANCE.toEntity(dto);

        solicitud.setCliente(cliente);
        solicitud.setFechaSolicitud(LocalDateTime.now());
        solicitud.setEstado(EstadoSolicitudEnum.BORRADOR);
        solicitud.setNumeroSerial(UUID.randomUUID());
        Solicitud saved = solicitudRepository.save(solicitud);
        log.debug("Solicitud guardada con ID: {} y número serial: {}", saved.getId(), saved.getNumeroSerial());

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
        log.info("Solicitud creada exitosamente con ID: {}", finalSaved.getId());
        return SolicitudMapper.INSTANCE.toSolicitudDTO(finalSaved);
    }

    @Transactional
    public SolicitudDTO update(UUID id, SolicitudActualizacionDTO solicitudDetails) {
        log.info("Actualizando solicitud con ID: {}", id);
        Solicitud solicitud = solicitudRepository.findById(id).
                orElseThrow(() -> {
                    log.error("Solicitud no encontrada con ID: {}", id);
                    return new EntityNotFoundException("Solicitud no encontrada con id: " + id);
                });

        Cliente cliente = validateClienteExists(solicitudDetails.getClienteId());
        solicitud.setCliente(cliente);
        solicitud.setDestinoLat(solicitudDetails.getDestinoLat());
        solicitud.setDestinoLng(solicitudDetails.getDestinoLng());
        solicitud.setOrigenLat(solicitudDetails.getOrigenLat());
        solicitud.setOrigenLng(solicitudDetails.getOrigenLng());
        solicitud.setDestinoDireccion(solicitudDetails.getDestinoDireccion());
        solicitud.setOrigenDireccion(solicitudDetails.getOrigenDireccion());
        Solicitud updated = solicitudRepository.save(solicitud);
        log.info("Solicitud actualizada exitosamente con ID: {}", updated.getId());
        return SolicitudMapper.INSTANCE.toSolicitudDTO(updated);
    }

    @Transactional
    public SolicitudDTO partialUpdate(UUID id, SolicitudActualizacionParcialDTO solicitudDetails) {
        log.info("Actualizando parcialmente solicitud con ID: {}", id);
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Solicitud no encontrada con ID: {}", id);
                    return new EntityNotFoundException("Solicitud no encontrada con id: " + id);
                });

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
        Solicitud updated = solicitudRepository.save(solicitud);
        log.info("Solicitud actualizada parcialmente con ID: {}", updated.getId());
        return SolicitudMapper.INSTANCE.toSolicitudDTO(updated);
    }

    @Transactional
    public void deleteById(UUID id) {
        log.info("Eliminando solicitud con ID: {}", id);
        if (!solicitudRepository.existsById(id)) {
            log.error("Solicitud no encontrada con ID: {}", id);
            throw new EntityNotFoundException("Solicitud no encontrada con id: " + id);
        }
        solicitudRepository.deleteById(id);
        log.info("Solicitud eliminada exitosamente con ID: {}", id);
    }


    public SeguimientoDTO getSeguimientoBySolicitudId(UUID id) {
        log.info("Obteniendo seguimiento de solicitud con ID: {}", id);
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Solicitud no encontrada con ID: {}", id);
                    return new EntityNotFoundException("Solicitud no encontrada con id: " + id);
                });

        List<EstadoSolicitudHistorialDTO> historialDTO =
                EstadoSolicitudHistorialMapper.INSTANCE.toDTOList(
                        solicitud.getHistorialEstados().stream()
                                .sorted(Comparator.comparing(EstadoSolicitudHistorial::getFechaInicio))
                                .toList()
                );

        log.debug("Consultando MS Rutas para obtener ruta con ID: {}", solicitud.getRutaId());
        ResponseEntity<RutaDetalleDTO> response = restRutasService.get()
                .uri("/api/rutas/" + solicitud.getRutaId())
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Error al obtener la ruta en MS Rutas. Status: {}", response.getStatusCode());
            throw new RuntimeException("Error al obtener la ruta en MS Rutas. Status: "
                    + response.getStatusCode());
        }

        RutaDetalleDTO ruta = response.getBody();
        if (ruta == null) {
            log.error("MS Rutas devolvió una respuesta sin body");
            throw new RuntimeException("MS Rutas devolvió una respuesta sin body");
        }

        UbicacionActual ubicacion = calcularUbicacionActual(ruta);

        SeguimientoDTO dto = new SeguimientoDTO();
        dto.setSolicitudId(solicitud.getId());
        dto.setContenedorId(solicitud.getContenedor().getId());
        dto.setEstadoSolicitud(solicitud.getEstado().name());
        dto.setUbicacionActual(ubicacion.descripcion);
        dto.setLatitudActual(ubicacion.lat);
        dto.setLongitudActual(ubicacion.lon);
        dto.setEventos(historialDTO);

        log.info("Seguimiento obtenido exitosamente para solicitud ID: {}", id);
        return dto;
    }


    private UbicacionActual calcularUbicacionActual(RutaDetalleDTO ruta) {
        log.debug("Calculando ubicación actual del contenedor");
        List<TramoGetDTO> tramos = ruta.getTramos();

        if (tramos == null || tramos.isEmpty()) {
            return new UbicacionActual(
                    "En origen: " + ruta.getDireccionOrigen(),
                    ruta.getLatitudOrigen(),
                    ruta.getLongitudOrigen()
            );
        }

        TramoGetDTO iniciado = tramos.stream()
                .filter(t -> t.getEstado().equalsIgnoreCase("INICIADO"))
                .findFirst()
                .orElse(null);

        if (iniciado != null) {
            return new UbicacionActual(
                    "En viaje entre " + iniciado.getDescripcionOrigen() +
                            " y " + iniciado.getDescripcionDestino(),
                    iniciado.getLatitudOrigen(),
                    iniciado.getLongitudOrigen()
            );
        }


        TramoGetDTO ultimoFinalizado = tramos.stream()
                .filter(t -> t.getEstado().equalsIgnoreCase("FINALIZADO"))
                .max(Comparator.comparing(TramoGetDTO::getOrden))
                .orElse(null);

        if (ultimoFinalizado != null) {

            boolean esUltimoTramo = ultimoFinalizado.getOrden() == tramos.size();

            if (esUltimoTramo) {
                return new UbicacionActual(
                        "En destino final",
                        ruta.getLatitudDestino(),
                        ruta.getLongitudDestino()
                );
            } else {
                return new UbicacionActual(
                        "En depósito: " + ultimoFinalizado.getDescripcionDestino(),
                        ultimoFinalizado.getLatitudDestino(),
                        ultimoFinalizado.getLongitudDestino()
                );
            }
        }
        return new UbicacionActual(
                "En origen: " + ruta.getDireccionOrigen(),
                ruta.getLatitudOrigen(),
                ruta.getLongitudOrigen()
        );
    }



    public ContenedorDTO getContenedoresBySolicitudId(UUID id) {
        log.info("Obteniendo contenedor de solicitud con ID: {}", id);
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Solicitud no encontrada con ID: {}", id);
                    return new EntityNotFoundException("Solicitud no encontrada con id: " + id);
                });
        return ContenedorMapper.INSTANCE.toContenedorDTO(solicitud.getContenedor());
    }

    public RutaDetalleDTO getRutasBySolicitudId(UUID id) {
        log.info("Obteniendo ruta de solicitud con ID: {}", id);
        Solicitud solicitud = findSolicitudById(id);
        if (solicitud.getRutaId() == null) {
            log.warn("Esta solicitud aún no tiene una ruta asignada. Solicitud ID: {}", id);
            return null;
        }

        log.debug("Consultando MS Rutas para ruta ID: {}", solicitud.getRutaId());
        ResponseEntity<RutaDetalleDTO> response = restRutasService.get()
                .uri("/api/rutas/" + solicitud.getRutaId())
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});
        
        if (response.getStatusCode().value() == 404) {
            log.error("Ruta no encontrada con ID: {}", solicitud.getRutaId());
            throw new EntityNotFoundException("Ruta no encontrada con id: " + solicitud.getRutaId());
        }
        
        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Error al obtener la ruta en MS Rutas. Status: {}", response.getStatusCode());
            throw new RuntimeException("Error al obtener la ruta en MS Rutas. Status: "
                    + response.getStatusCode());
        }
        
        RutaDetalleDTO ruta = response.getBody();
        if (ruta == null) {
            log.error("MS Rutas devolvió una respuesta sin body");
            throw new RuntimeException("MS Rutas devolvió una respuesta sin body");
        }
        log.debug("Ruta obtenida exitosamente");
        return ruta;
    }

    public void updateState(Solicitud solicitud, EstadoSolicitudEnum estadoUpdate) {
            log.info("Actualizando estado de solicitud {} a {}", solicitud.getId(), estadoUpdate);

            List<EstadoSolicitudHistorial> historialEstados = solicitud.getHistorialEstados();

            if (historialEstados == null || historialEstados.isEmpty()) {
                log.error("La solicitud {} no tiene historial de estados", solicitud.getId());
                throw new IllegalStateException("La solicitud no tiene historial de estados.");
            }

            EstadoSolicitudHistorial ultimoEstado = historialEstados.stream()
                    .max(Comparator.comparing(EstadoSolicitudHistorial::getFechaInicio))
                    .orElse(null);

            ultimoEstado.setFechaFin(LocalDateTime.now());


            EstadoSolicitudHistorial nuevoEstado = estadoSolicitudHistorialService.save(
                    new EstadoSolicitudHistorialCreacionDTO(solicitud, estadoUpdate)
            );

            historialEstados.add(nuevoEstado);
            solicitud.setHistorialEstados(historialEstados);
            solicitud.setEstado(estadoUpdate);
            log.debug("Estado de solicitud actualizado exitosamente");
    }

    public SolicitudDTO updateRuta(UUID id, UUID rutaUpdate) {
        log.info("Asignando ruta {} a solicitud {}", rutaUpdate, id);
        Solicitud solicitud = findSolicitudById(id);

        if (solicitud.getRutaId() != null) {
            log.warn("La solicitud {} ya tiene una ruta asignada: {}", id, solicitud.getRutaId());
            throw new IllegalStateException("La solicitud ya tiene una ruta asignada.");
        }

        log.debug("Seleccionando ruta en MS Rutas");
        ResponseEntity<RutaGetDTO> response = restRutasService.patch()
                .uri("/api/rutas/seleccion/{id}", rutaUpdate)
                .retrieve()
                .toEntity(RutaGetDTO.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Error al seleccionar la ruta en MS Rutas. Status: {}", response.getStatusCode());
            throw new RuntimeException(
                    "Error al seleccionar la ruta en el servicio de Rutas. Status: "
                            + response.getStatusCode()
            );
        }
        RutaGetDTO ruta = response.getBody();
        if (ruta == null) {
            log.error("MS Rutas devolvió una respuesta sin body");
            throw new RuntimeException("MS Rutas devolvió una respuesta sin body");
        }

        solicitud.setRutaId(rutaUpdate);
        updateState(solicitud, EstadoSolicitudEnum.PROGRAMADA);
        solicitud.setCostoEstimado(ruta.getCostoEstimado());
        solicitud.setTiempoEstimadoMin(ruta.getTiempoEstimado());
        Solicitud saved = solicitudRepository.save(solicitud);
        log.info("Ruta asignada exitosamente a solicitud {}", id);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(saved);
    }

    public List<EstadoSolicitudHistorialDTO> getHistorialBySolicitudId(UUID id) {
        log.info("Obteniendo historial de estados de solicitud con ID: {}", id);
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(
                () -> {
                    log.error("Solicitud no encontrada con ID: {}", id);
                    return new EntityNotFoundException("Solicitud no encontrada con id: " + id);
                }
        );
        List<EstadoSolicitudHistorialDTO> historial = EstadoSolicitudHistorialMapper.INSTANCE.toDTOList(solicitud.getHistorialEstados());
        log.debug("Se encontraron {} estados en el historial", historial.size());
        return historial;
    }

    public Solicitud findSolicitudById(UUID id) {
        log.debug("Buscando entidad Solicitud con ID: {}", id);
        return solicitudRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Solicitud no encontrada con ID: {}", id);
                    return new EntityNotFoundException("Solicitud no encontrada con id: " + id);
                });
    }

    private Cliente validateClienteExists(UUID clienteId) {
        log.debug("Validando existencia de cliente con ID: {}", clienteId);
        return clienteService.findClienteById(clienteId);
    }

    public List<RutaTentativaDTO> getRutasTentativasBySolicitudId(UUID id) {
        log.info("Obteniendo rutas tentativas para solicitud con ID: {}", id);
        Solicitud solicitud = findSolicitudById(id);

        RutaPostDTO rutaPostDTO = getRutaPostDTO(solicitud);

        log.debug("Consultando MS Rutas para obtener rutas tentativas");
        ResponseEntity<List<RutaTentativaDTO>> response = restRutasService.post()
                .uri("/api/rutas/rutas-tentativas")
                .body(rutaPostDTO)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Error al obtener las rutas tentativas en MS Rutas. Status: {}", response.getStatusCode());
            throw new RuntimeException("Error al obtener las rutas tentativas en MS Rutas. Status: "
                    + response.getStatusCode());
        }

        List<RutaTentativaDTO> rutasTentativas = response.getBody();
        if (rutasTentativas == null) {
            log.error("MS Rutas devolvió una respuesta sin body");
            throw new RuntimeException("MS Rutas devolvió una respuesta sin body");
        }
        log.info("Se obtuvieron {} rutas tentativas", rutasTentativas.size());
        return rutasTentativas;
    }

    private static RutaPostDTO getRutaPostDTO(Solicitud solicitud) {
        RutaPostDTO rutaPostDTO = new RutaPostDTO();
        rutaPostDTO.setSolicitudId(solicitud.getId());
        rutaPostDTO.setOrigenLat(solicitud.getOrigenLat());
        rutaPostDTO.setOrigenLng(solicitud.getOrigenLng());
        rutaPostDTO.setDestinoLat(solicitud.getDestinoLat());
        rutaPostDTO.setDestinoLng(solicitud.getDestinoLng());
        rutaPostDTO.setOrigenDireccion(solicitud.getOrigenDireccion());
        rutaPostDTO.setDestinoDireccion(solicitud.getDestinoDireccion());
        return rutaPostDTO;
    }

    public SolicitudDTO iniciarSolicitud(UUID id) {
        log.info("Iniciando solicitud con ID: {}", id);
        Solicitud solicitud = findSolicitudById(id);
        updateState(solicitud, EstadoSolicitudEnum.EN_TRANSITO);
        Solicitud saved = solicitudRepository.save(solicitud);
        Contenedor contenedor = solicitud.getContenedor();
        contenedorService.updateState(contenedor, EstadoContenedorEnum.EN_TRANSITO);
        log.info("Solicitud iniciada exitosamente con ID: {}", id);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(saved);
    }

    public SolicitudDTO finalizarSolicitud(UUID id, RutaGetDTO rutaDto) {
        log.info("Finalizando solicitud con ID: {}", id);
        Solicitud solicitud = findSolicitudById(id);
        updateState(solicitud, EstadoSolicitudEnum.ENTREGADA);
        Contenedor contenedor = solicitud.getContenedor();
        contenedorService.updateState(contenedor, EstadoContenedorEnum.ENTREGADO);
        solicitud.setCostoFinal(rutaDto.getCostoReal());
        solicitud.setTiempoRealMin(rutaDto.getTiempoReal());
        solicitudRepository.save(solicitud);
        log.info("Solicitud finalizada exitosamente con ID: {}", id);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitud);
    }
}

