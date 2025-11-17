package back.solicitudes.Services;

import back.solicitudes.DTOs.contenedor.*;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoContenedorEnum;
import back.solicitudes.Repositories.ContenedorRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorService {

    private static final Logger log = LoggerFactory.getLogger(ContenedorService.class);

    @Autowired
    private ContenedorRepository contenedorRepository;

    // El Mapper para las traducciones
    private final ContenedorMapper mapper = ContenedorMapper.INSTANCE;

    public List<ContenedorDTO> findAllDTO() {
        log.info("Obteniendo lista de todos los contenedores");
        List<Contenedor> contenedores = contenedorRepository.findAll();
        List<ContenedorDTO> contenedoresDTO = mapper.toContenedorDTO(contenedores);
        log.debug("Se encontraron {} contenedores", contenedoresDTO.size());
        return contenedoresDTO;
    }

    public ContenedorDetalleDTO findByIdDTO(UUID id) {
        log.info("Buscando contenedor con ID: {}", id);
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Contenedor no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Contenedor no encontrado con id: " + id);
                });
        log.debug("Contenedor encontrado con identificador único: {}", contenedor.getIdentificadorUnico());
        return mapper.toDetalleDTO(contenedor);
    }

    @Transactional
    public Contenedor createContenedor(ContenedorCreacionDTO contenedorCreacionDTO) {
        log.info("Creando nuevo contenedor para solicitud ID: {}", contenedorCreacionDTO.getSolicitud().getId());
        Contenedor contenedor = new Contenedor();
        contenedor.setVolumen(contenedorCreacionDTO.getVolumen());
        contenedor.setPeso(contenedorCreacionDTO.getPeso());
        contenedor.setIdentificadorUnico(UUID.randomUUID());
        contenedor.setCliente(contenedorCreacionDTO.getSolicitud().getCliente());
        contenedor.setSolicitud(contenedorCreacionDTO.getSolicitud());
        contenedor.setEstado(EstadoContenedorEnum.EN_ORIGEN);
        Contenedor saved = contenedorRepository.save(contenedor);
        log.info("Contenedor creado exitosamente con ID: {}", saved.getId());
        return saved;
    }

    @Transactional
    public ContenedorDTO update(UUID id, ContenedorActualizacionDTO dto) {
        log.info("Actualizando contenedor con ID: {}", id);
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Contenedor no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Contenedor no encontrado con id: " + id);
                });

        contenedor.setPeso(dto.getPeso());
        contenedor.setVolumen(dto.getVolumen());

        Contenedor updated = contenedorRepository.save(contenedor);
        log.info("Contenedor actualizado exitosamente con ID: {}", updated.getId());
        return mapper.toContenedorDTO(updated);
    }

    @Transactional
    public ContenedorDTO partialUpdate(UUID id, ContenedorActualizacionParcialDTO dto) {
        log.info("Actualizando parcialmente contenedor con ID: {}", id);
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Contenedor no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Contenedor no encontrado con id: " + id);
                });

        if (dto.getPeso() != null) {
            contenedor.setPeso(dto.getPeso());
            log.debug("Peso actualizado para contenedor {}", id);
        }
        if (dto.getVolumen() != null) {
            contenedor.setVolumen(dto.getVolumen());
            log.debug("Volumen actualizado para contenedor {}", id);
        }

        Contenedor updated = contenedorRepository.save(contenedor);
        log.info("Contenedor actualizado parcialmente con ID: {}", updated.getId());
        return mapper.toContenedorDTO(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Eliminando contenedor con ID: {}", id);
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Contenedor no encontrado con ID: {}", id);
                    return new EntityNotFoundException("Contenedor no encontrado con id: " + id);
                });
        contenedorRepository.delete(contenedor);
        log.info("Contenedor eliminado exitosamente con ID: {}", id);
    }

    public List<ContenedorDTO> getContenedoresPendientes(String estadoStr) {
        log.info("Obteniendo contenedores pendientes con estado: {}", estadoStr);
        EstadoContenedorEnum estado = parseEstado(estadoStr);

        // Si el estado es null → devolver todos menos ENTREGADO
        if (estado == null || estado == EstadoContenedorEnum.ENTREGADO) {
            List<ContenedorDTO> contenedores = ContenedorMapper.INSTANCE.toContenedorDTO(
                    contenedorRepository.findByEstadoNot(EstadoContenedorEnum.ENTREGADO));
            log.debug("Se encontraron {} contenedores pendientes", contenedores.size());
            return contenedores;
        }

        // Si el estado es válido → devolver solo ese estado
        List<ContenedorDTO> contenedores = ContenedorMapper.INSTANCE.toContenedorDTO(
                contenedorRepository.findByEstado(estado));
        log.debug("Se encontraron {} contenedores con estado {}", contenedores.size(), estado);
        return contenedores;
    }

    private EstadoContenedorEnum parseEstado(String estadoStr) {
        if (estadoStr == null || estadoStr.trim().isEmpty()) return null;

        try {
            return EstadoContenedorEnum.valueOf(estadoStr.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            log.warn("Estado de contenedor inválido: {}", estadoStr);
            // El estado no existe en el enum
            return null;
        }
    }

    public void updateState(Contenedor contenedor, EstadoContenedorEnum estadoContenedorEnum) {
        log.info("Actualizando estado del contenedor {} a {}", contenedor.getId(), estadoContenedorEnum);
        contenedor.setEstado(estadoContenedorEnum);
        contenedorRepository.save(contenedor);
        log.debug("Estado del contenedor actualizado exitosamente");
    }
}