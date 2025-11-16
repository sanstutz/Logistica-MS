package back.depositos.msdepositos.Services;

import back.depositos.msdepositos.DTOs.request.DepositoRequestDTO;
import back.depositos.msdepositos.DTOs.request.EntradaContenedorDTO;
import back.depositos.msdepositos.DTOs.response.ContenedorEnDepositoResponseDTO;
import back.depositos.msdepositos.DTOs.response.DepositoConContenedoresDTO;
import back.depositos.msdepositos.DTOs.response.DepositoDisponibleDTO;
import back.depositos.msdepositos.DTOs.response.DepositoResponseDTO;
import back.depositos.msdepositos.DTOs.tarifas.TarifaDepositoDTO;
import back.depositos.msdepositos.Exceptions.DepositoNotFoundException;
import back.depositos.msdepositos.Mappers.CiudadMapper;
import back.depositos.msdepositos.Mappers.ContenedorEnDepositoMapper;
import back.depositos.msdepositos.Mappers.DepositoMapper;
import back.depositos.msdepositos.Models.ContenedorEnDeposito;
import back.depositos.msdepositos.Models.Deposito;
import back.depositos.msdepositos.Models.EstadoContenedor;
import back.depositos.msdepositos.Models.EstadoDeposito;
import back.depositos.msdepositos.Repositories.DepositoRepository;
import jakarta.persistence.EntityNotFoundException;
import back.depositos.msdepositos.Repositories.CiudadRepository;
import back.depositos.msdepositos.Repositories.ContenedorRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClientException;

@Service
@RequiredArgsConstructor
public class DepositoService {

    private final DepositoRepository depositoRepository;
    private final ContenedorRepository contenedorRepository;

    private final CiudadService ciudadService;

    private final DepositoMapper depositoMapper;
    private final ContenedorEnDepositoMapper contenedorEnDepositoMapper;

    private final RestClient restClientTarifas;

    private static final Logger logger = LoggerFactory.getLogger(DepositoService.class);

    @Transactional(readOnly = true)
    public List<DepositoResponseDTO> obtenerTodos(String nombre) {
        logger.info("Obteniendo todos los depósitos. Filtro nombre: {}", nombre);
        List<Deposito> depositos;
        if (nombre != null && !nombre.isEmpty()) {
            logger.debug("Filtrando depósitos por nombre: {}", nombre);
            return depositoMapper.toResponseDTOList(
                    depositoRepository.findByNombreContainingIgnoreCase(nombre));
        }
        depositos = depositoRepository.findAll();
        logger.info("Se encontraron {} depósitos", depositos.size());
        return depositoMapper.toResponseDTOList(depositos);
    }

    public DepositoResponseDTO findById(UUID id) {
        logger.info("Buscando depósito por ID: {}", id);
        Deposito deposito = depositoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Depósito no encontrado con ID: {}", id);
                    return new DepositoNotFoundException(id);
                });
        logger.debug("Depósito encontrado: {}", deposito.getNombre());
        return depositoMapper.toResponseDTO(deposito);
    }

    public DepositoConContenedoresDTO buscarDeposito(UUID id, boolean incluirRetirados) {
        logger.info("Buscando depósito con contenedores. ID: {}, incluirRetirados: {}", id, incluirRetirados);
        Deposito deposito = depositoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Depósito no encontrado con ID: {}", id);
                    return new DepositoNotFoundException(id);
                });
        DepositoConContenedoresDTO dto = depositoMapper.toResponseWithContenedoresDTO(deposito);
        if (!incluirRetirados) {
            logger.debug("Filtrando contenedores retirados");
            dto.setContenedoresEnDeposito(deposito.getContenedoresEnDeposito().stream()
                    .filter(c -> c.getEstadoActual() == EstadoContenedor.EN_DEPOSITO)
                    .map(contenedorEnDepositoMapper::toResponseDTO).toList());
        }
        logger.info("Depósito encontrado con {} contenedores", dto.getContenedoresEnDeposito().size());
        return dto;
    }

    @Transactional
    public DepositoResponseDTO guardarDeposito(DepositoRequestDTO depositoRequestDTO) {
        logger.info("Guardando nuevo depósito: {}", depositoRequestDTO.getNombre());
        Deposito deposito = depositoMapper.toEntity(depositoRequestDTO);
        deposito.setCiudad(ciudadService.findById((depositoRequestDTO.getCiudadId())));
        deposito.setEstado(EstadoDeposito.ACTIVO);
        Deposito depositoGuardado = depositoRepository.save(deposito);
        logger.debug("Depósito guardado con ID: {}", depositoGuardado.getId());

        // esto tiene que ir después de guardar el depósito para tener el ID
        logger.info("Creando tarifa para el depósito ID: {}", depositoGuardado.getId());
        HttpStatusCode status = crearTarifa(depositoGuardado.getId(), deposito.getCostoEstadiaDiaria());
        if (!status.is2xxSuccessful()) {
            logger.error("Error al crear la tarifa para el depósito ID: {}. Status: {}", depositoGuardado.getId(), status);
            depositoRepository.deleteById(depositoGuardado.getId()); // no persistir depósito si falla la creación de
                                                                     // tarifa
            throw new RuntimeException("Error al crear la tarifa para el depósito");
        }
        logger.info("Depósito creado exitosamente con ID: {}", depositoGuardado.getId());
        return depositoMapper.toResponseDTO(depositoGuardado);
    }

    @Transactional
    public DepositoResponseDTO updateDeposito(UUID id, DepositoRequestDTO depositoRequestDTO) {
        logger.info("Actualizando depósito ID: {}", id);
        Deposito deposito = depositoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Depósito no encontrado con ID: {}", id);
                    return new DepositoNotFoundException(id);
                });

        if (deposito.getCostoEstadiaDiaria() != depositoRequestDTO.getCostoEstadiaDiaria()) {
            logger.info("Actualizando tarifa para depósito ID: {}. Nueva tarifa: {}", id, depositoRequestDTO.getCostoEstadiaDiaria());
            HttpStatusCode status = actualizarTarifa(deposito.getId(), depositoRequestDTO.getCostoEstadiaDiaria());
            if (status.isSameCodeAs(HttpStatus.NOT_FOUND)) {
                logger.warn("Tarifa no encontrada, creando nueva tarifa para depósito ID: {}", id);
                status = crearTarifa(deposito.getId(), depositoRequestDTO.getCostoEstadiaDiaria());
            }
            if (!status.is2xxSuccessful()) {
                logger.error("Error al actualizar la tarifa para el depósito ID: {}. Status: {}", id, status);
                throw new RuntimeException("Error al actualizar la tarifa para el depósito");
            }
        }

        depositoMapper.updateEntityFromDTO(depositoRequestDTO, deposito);
        deposito.setCiudad(ciudadService.findById((depositoRequestDTO.getCiudadId())));

        Deposito depositoActualizado = depositoRepository.save(deposito);
        logger.info("Depósito actualizado exitosamente con ID: {}", id);
        return depositoMapper.toResponseDTO(depositoActualizado);
    }

    @Transactional
    public void borrarDeposito(UUID id) {
        logger.info("Borrando depósito ID: {}", id);
        if (!depositoRepository.existsById(id)) {
            logger.error("Depósito no encontrado con ID: {}", id);
            throw new DepositoNotFoundException(id);
        }
        Deposito deposito = depositoRepository.findById(id).get();
        logger.debug("Eliminando tarifa asociada al depósito ID: {}", id);
        HttpStatusCode status = borrarTarifa(deposito.getId());
        if (!status.is2xxSuccessful()) {
            logger.warn("No se pudo borrar la tarifa para el depósito ID: {}. Status: {}", id, status);
            // hacer un warning nomas
            // throw new RuntimeException("Error al borrar la tarifa para el depósito");
        }
        depositoRepository.deleteById(id);
        logger.info("Depósito borrado exitosamente con ID: {}", id);
    }

    private HttpStatusCode crearTarifa(UUID id, double tarifa) {
        logger.debug("Creando tarifa remota para depósito ID: {}, tarifa: {}", id, tarifa);
        TarifaDepositoDTO dto = new TarifaDepositoDTO(
                id,
                tarifa,
                LocalDate.now(),
                LocalDate.now().plusYears(1));
        try {
            HttpStatusCode status = restClientTarifas.post()
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            logger.debug("Tarifa creada exitosamente. Status: {}", status);
            return status;
        } catch (RestClientResponseException ex) {
            // El servicio remoto devolvió una respuesta de error (4xx o 5xx)
            logger.warn("Error al crear tarifa remota: {} - {}", ex.getStatusCode().value(),
                    ex.getResponseBodyAsString());
            // Devolvemos el código que vino del remoto como HttpStatusCode
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            // Otros errores del cliente (conexión, timeouts, etc.)
            logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    private HttpStatusCode actualizarTarifa(UUID id, double tarifa) {
        logger.debug("Actualizando tarifa remota para depósito ID: {}, nueva tarifa: {}", id, tarifa);
        TarifaDepositoDTO dto = new TarifaDepositoDTO(
                id,
                tarifa,
                LocalDate.now(),
                LocalDate.now().plusYears(1));
        try {
            HttpStatusCode status = restClientTarifas.put()
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            logger.debug("Tarifa actualizada exitosamente. Status: {}", status);
            return status;
        } catch (RestClientResponseException ex) {
            // El servicio remoto devolvió una respuesta de error (4xx o 5xx)
            logger.warn("Error al actualizar tarifa remota: {} - {}", ex.getStatusCode().value(),
                    ex.getResponseBodyAsString());
            // Devolvemos el código que vino del remoto como HttpStatusCode
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            // Otros errores del cliente (conexión, timeouts, etc.)
            logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    private HttpStatusCode borrarTarifa(UUID id) {
        logger.debug("Borrando tarifa remota para depósito ID: {}", id);
        try {
            HttpStatusCode status = restClientTarifas.delete()
                    .uri("/deposito/{id}", id)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            logger.debug("Tarifa borrada exitosamente. Status: {}", status);
            return status;
        } catch (RestClientResponseException ex) {
            logger.warn("Error al borrar tarifa remota: {} - {}", ex.getStatusCode().value(),
                    ex.getResponseBodyAsString());
            return ex.getStatusCode();
        } catch (RestClientException ex) {
            logger.error("Error de comunicación con el servicio de tarifas", ex);
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
    }

    public List<DepositoDisponibleDTO> getDepositosDisponibles() {
        logger.info("Obteniendo depósitos disponibles");
        List<Deposito> depositos = depositoRepository.findByEstado(EstadoDeposito.ACTIVO);
        logger.info("Se encontraron {} depósitos disponibles", depositos.size());
        return depositoMapper.toDisponibleDTO(depositos);
    }

    @Transactional
    public DepositoResponseDTO changeEstado(UUID id, EstadoDeposito estado) {
        logger.info("Cambiando estado del depósito ID: {} a {}", id, estado);
        Deposito deposito = depositoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Depósito no encontrado con ID: {}", id);
                    return new DepositoNotFoundException(id);
                });
        deposito.setEstado(estado);
        Deposito depositoActualizado = depositoRepository.save(deposito);
        logger.info("Estado del depósito ID: {} actualizado exitosamente a {}", id, estado);
        return depositoMapper.toResponseDTO(depositoActualizado);
    }

    public ContenedorEnDepositoResponseDTO registrarEntradaContenedor(UUID depositoId, EntradaContenedorDTO dto) {
        logger.info("Registrando entrada de contenedor {} en depósito ID: {}", dto.getContenedorId(), depositoId);
        Deposito deposito = depositoRepository.findById(depositoId)
                .orElseThrow(() -> {
                    logger.error("Depósito no encontrado con ID: {}", depositoId);
                    return new DepositoNotFoundException(depositoId);
                });
        ContenedorEnDeposito contenedor = ContenedorEnDeposito.builder()
                .depositoId(depositoId)
                .contenedorId(dto.getContenedorId())
                .tramoOrigenId(dto.getTramoOrigenId())
                .tramoDestinoId(dto.getTramoDestinoId())
                .fechaIngreso(LocalDateTime.now())
                .estadoActual(EstadoContenedor.EN_DEPOSITO)
                .build();
        deposito.getContenedoresEnDeposito().add(contenedor);
        depositoRepository.save(deposito);
        logger.info("Contenedor {} registrado exitosamente en depósito ID: {}", dto.getContenedorId(), depositoId);
        return contenedorEnDepositoMapper.toResponseDTO(contenedor);
    }

    public ContenedorEnDepositoResponseDTO registrarSalidaContenedor(UUID depositoId, UUID contenedorId) {
        logger.info("Registrando salida de contenedor {} del depósito ID: {}", contenedorId, depositoId);
        Deposito deposito = depositoRepository.findById(depositoId)
                .orElseThrow(() -> {
                    logger.error("Depósito no encontrado con ID: {}", depositoId);
                    return new DepositoNotFoundException(depositoId);
                });
        ContenedorEnDeposito contenedor = deposito.getContenedoresEnDeposito().stream()
                .filter(c -> c.getContenedorId().equals(contenedorId))
                .findFirst()
                .orElseThrow(() -> {
                    logger.error("Contenedor {} no encontrado en el depósito ID: {}", contenedorId, depositoId);
                    return new EntityNotFoundException("Contenedor no encontrado en el depósito");
                });
        if (contenedor.getEstadoActual() == EstadoContenedor.RETIRADO) {
            logger.warn("Intento de retirar contenedor {} que ya fue retirado del depósito ID: {}", contenedorId, depositoId);
            throw new IllegalStateException("El contenedor ya fue retirado del depósito");
        }
        contenedor.setFechaSalida(LocalDateTime.now());
        contenedor.setEstadoActual(EstadoContenedor.RETIRADO);
        depositoRepository.save(deposito);
        logger.info("Contenedor {} retirado exitosamente del depósito ID: {}", contenedorId, depositoId);
        return contenedorEnDepositoMapper.toResponseDTO(contenedor);
    }

    @Transactional
    public void eliminarContenedorDeDeposito(UUID contenedorId) {
        logger.info("Eliminando contenedor {} de todos los depósitos", contenedorId);
        contenedorRepository.deleteByContenedorId(contenedorId);
        logger.info("Contenedor {} eliminado exitosamente", contenedorId);
    }
}
