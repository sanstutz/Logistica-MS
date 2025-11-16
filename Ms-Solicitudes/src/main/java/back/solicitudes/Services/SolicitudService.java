package back.solicitudes.Services;

import back.solicitudes.DTOs.rutas.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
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
        return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitudRepository.findAll());
    }

    public SolicitudDetalleDTO findById(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada con id: " + id));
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


    public SeguimientoDTO getSeguimientoBySolicitudId(UUID id) {

        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada con id: " + id));

        List<EstadoSolicitudHistorialDTO> historialDTO =
                EstadoSolicitudHistorialMapper.INSTANCE.toDTOList(
                        solicitud.getHistorialEstados().stream()
                                .sorted(Comparator.comparing(EstadoSolicitudHistorial::getFechaInicio))
                                .toList()
                );

        ResponseEntity<RutaDetalleDTO> response = restRutasService.get()
                .uri("/api/rutas/" + solicitud.getRutaId())
                .retrieve()
                .toEntity(new ParameterizedTypeReference<RutaDetalleDTO>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Error al obtener la ruta en MS Rutas. Status: "
                    + response.getStatusCode());
        }

        RutaDetalleDTO ruta = response.getBody();
        if (ruta == null) {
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

        return dto;
    }


    private UbicacionActual calcularUbicacionActual(RutaDetalleDTO ruta) {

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
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada con id: " + id));
        return ContenedorMapper.INSTANCE.toContenedorDTO(solicitud.getContenedor());
    }

    public RutaDetalleDTO getRutasBySolicitudId(UUID id) {
        Solicitud solicitud = findSolicitudById(id);
        if (solicitud.getRutaId() == null) {
            log.warn("Esta solicitud aún no tiene una ruta asignada.");
            return null;
        }
        ResponseEntity<RutaDetalleDTO> response = restRutasService.get()
                .uri("/api/rutas/" + solicitud.getRutaId())
                .retrieve()
                .toEntity(new ParameterizedTypeReference<RutaDetalleDTO>() {});
        
        if (response.getStatusCode().value() == 404) {
            throw  new EntityNotFoundException("Ruta no encontrada con id: " + solicitud.getRutaId());
        }
        
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Error al obtener la ruta en MS Rutas. Status: "
                    + response.getStatusCode());
        }
        
        RutaDetalleDTO ruta = response.getBody();
        if (ruta == null) {
            throw new RuntimeException("MS Rutas devolvió una respuesta sin body");
        }
        return ruta;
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

        if (solicitud.getRutaId() != null) {
            throw new IllegalStateException("La solicitud ya tiene una ruta asignada.");
        }

        ResponseEntity<RutaGetDTO> response = restRutasService.patch()
                .uri("/api/rutas/seleccion/{id}", rutaUpdate)
                .retrieve()
                .toEntity(RutaGetDTO.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException(
                    "Error al seleccionar la ruta en el servicio de Rutas. Status: "
                            + response.getStatusCode()
            );
        }
        RutaGetDTO ruta = response.getBody();

        solicitud.setRutaId(rutaUpdate);
        solicitud.setEstado(EstadoSolicitudEnum.PROGRAMADA);
        solicitud.setCostoEstimado(ruta.getCostoEstimado());
        solicitud.setTiempoEstimadoMin(ruta.getTiempoEstimado());
        Solicitud saved = solicitudRepository.save(solicitud);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(saved);
    }

    public SolicitudDTO updateCostosFinales(UUID id, Map<String, Object> costosFinalesUpdate) {
        return null;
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

    public List<RutaTentativaDTO> getRutasTentativasBySolicitudId(UUID id) {
        Solicitud solicitud = findSolicitudById(id);


        RutaPostDTO rutaPostDTO = getRutaPostDTO(solicitud);

        ResponseEntity<List<RutaTentativaDTO>> response = restRutasService.post()
                .uri("/api/rutas/rutas-tentativas")
                .body(rutaPostDTO)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Error al obtener las rutas tentativas en MS Rutas. Status: "
                    + response.getStatusCode());
        }

        List<RutaTentativaDTO> rutasTentativas = response.getBody();
        if (rutasTentativas == null) {
            throw new RuntimeException("MS Rutas devolvió una respuesta sin body");
        }
        return rutasTentativas;
    }

    private static RutaPostDTO getRutaPostDTO(Solicitud solicitud) {
        RutaPostDTO rutaPostDTO = new RutaPostDTO();
        rutaPostDTO.setSolicitudId(solicitud.getId());
        rutaPostDTO.setLatitudOrigen(solicitud.getOrigenLat());
        rutaPostDTO.setLongitudOrigen(solicitud.getOrigenLng());
        rutaPostDTO.setLatitudDestino(solicitud.getDestinoLat());
        rutaPostDTO.setLongitudDestino(solicitud.getDestinoLng());
        rutaPostDTO.setDireccionOrigen(solicitud.getOrigenDireccion());
        rutaPostDTO.setDireccionDestino(solicitud.getDestinoDireccion());
        return rutaPostDTO;
    }

    public SolicitudDTO iniciarSolicitud(UUID id) {
        Solicitud solicitud = findSolicitudById(id);
        solicitud.setEstado(EstadoSolicitudEnum.EN_TRANSITO);
        solicitudRepository.save(solicitud);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitud);
    }

    public SolicitudDTO finalizarSolicitud(UUID id, RutaGetDTO rutaDto) {
        Solicitud solicitud = findSolicitudById(id);
        solicitud.setEstado(EstadoSolicitudEnum.ENTREGADA);
        solicitud.setCostoFinal(rutaDto.getCostoEstimado());
        solicitud.setTiempoRealMin(rutaDto.getTiempoEstimado());
        solicitudRepository.save(solicitud);
        return SolicitudMapper.INSTANCE.toSolicitudDTO(solicitud);
    }
}