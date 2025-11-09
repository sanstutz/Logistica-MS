package back.solicitudes.Services;

import back.solicitudes.DTOs.contenedor.ContenedorCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDetalleDTO;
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

    // Métodos que retornan DTOs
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
                solicitud,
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
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Solicitud no encontrada con id: " + id)
        );
        log.warn("Implementar este endpoint" + solicitud.toString());
        // Implementación pendienteq
        return null;
    }

    public SolicitudDTO updateState(UUID id, String estadoUpdate) {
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
        // Implementación pendiente
        return null;
    }

    public SolicitudDTO updateCostosFinales(UUID id, Map<String, Object> costosFinalesUpdate) {
        // Implementación pendiente
        return null;
    }

    public Map<String, Object> getRutasTentativasBySolicitudId(UUID id) {

        // Implementación pendiente
        return null;
    }

    public List<EstadoSolicitudHistorialDTO> getHistorialBySolicitudId(UUID id) {
        Solicitud solicitud = solicitudRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Solicitud no encontrada con id: " + id)
        );
        return EstadoSolicitudHistorialMapper.INSTANCE.toDTOList(solicitud.getHistorialEstados());
    }

    private Cliente validateClienteExists(UUID clienteId) {
        return clienteService.findClienteById(clienteId);
    }
}
