package back.solicitudes.Services;

import back.solicitudes.DTOs.contenedor.*;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoContenedorEnum;
import back.solicitudes.Repositories.ContenedorRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorService {

    @Autowired
    private ContenedorRepository contenedorRepository;

    // El Mapper para las traducciones
    private final ContenedorMapper mapper = ContenedorMapper.INSTANCE;

    public List<ContenedorDTO> findAllDTO() {
        List<Contenedor> contenedores = contenedorRepository.findAll();
        return mapper.toContenedorDTO(contenedores);
    }

    public ContenedorDetalleDTO findByIdDTO(UUID id) {
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contenedor no encontrado con id: " + id));
        return mapper.toDetalleDTO(contenedor);
    }

    @Transactional
    public Contenedor createContenedor(ContenedorCreacionDTO contenedorCreacionDTO) {
        Contenedor contenedor = new Contenedor();
        contenedor.setVolumen(contenedorCreacionDTO.getVolumen());
        contenedor.setPeso(contenedorCreacionDTO.getPeso());
        contenedor.setIdentificadorUnico(UUID.randomUUID());
        contenedor.setCliente(contenedorCreacionDTO.getSolicitud().getCliente());
        contenedor.setSolicitud(contenedorCreacionDTO.getSolicitud());
        contenedor.setEstado(EstadoContenedorEnum.EN_ORIGEN);
        return contenedorRepository.save(contenedor);
    }
    @Transactional
    public ContenedorDTO update(UUID id, ContenedorActualizacionDTO dto) {
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contenedor no encontrado con id: " + id));

        contenedor.setPeso(dto.getPeso());
        contenedor.setVolumen(dto.getVolumen());

        Contenedor updated = contenedorRepository.save(contenedor);
        return mapper.toContenedorDTO(updated);
    }
    @Transactional
    public ContenedorDTO partialUpdate(UUID id, ContenedorActualizacionParcialDTO dto) {
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contenedor no encontrado con id: " + id));

        if (dto.getPeso() != null) {
            contenedor.setPeso(dto.getPeso());
        }
        if (dto.getVolumen() != null) {
            contenedor.setVolumen(dto.getVolumen());
        }

        Contenedor updated = contenedorRepository.save(contenedor);
        return mapper.toContenedorDTO(updated);
    }

    public ContenedorDetalleDTO updateEstado(UUID id, String estadoUpdate) {
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contenedor no encontrado con id: " + id));
        try {
            EstadoContenedorEnum nuevoEstado = EstadoContenedorEnum.valueOf(estadoUpdate.toUpperCase());
            contenedor.setEstado(nuevoEstado);
            Contenedor updated = contenedorRepository.save(contenedor);
            return mapper.toDetalleDTO(updated);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado no válido: " + estadoUpdate);
        }
    }

    @Transactional
    public void delete(UUID id) {
        Contenedor contenedor = contenedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contenedor no encontrado con id: " + id));
        contenedorRepository.delete(contenedor);
    }

    public List<ContenedorDTO> getContenedoresPendientes(String estadoStr) {
        EstadoContenedorEnum estado = parseEstado(estadoStr);

        // Si el estado es null → devolver todos menos ENTREGADO
        if (estado == null || estado == EstadoContenedorEnum.ENTREGADO) {
            return ContenedorMapper.INSTANCE.toContenedorDTO(
                    contenedorRepository.findByEstadoNot(EstadoContenedorEnum.ENTREGADO));
        }

        // Si el estado es válido → devolver solo ese estado
        return ContenedorMapper.INSTANCE.toContenedorDTO(
                contenedorRepository.findByEstado(estado));
    }

    private EstadoContenedorEnum parseEstado(String estadoStr) {
        if (estadoStr == null || estadoStr.trim().isEmpty()) return null;

        try {
            return EstadoContenedorEnum.valueOf(estadoStr.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            // El estado no existe en el enum
            return null;
        }
    }
}