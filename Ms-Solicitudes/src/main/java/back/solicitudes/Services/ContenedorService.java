package back.solicitudes.Services;

import back.solicitudes.DTOs.contenedor.ContenedorCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDetalleDTO;
import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.Mappers.ContenedorMapper;
import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoContenedorEnum;
import back.solicitudes.Models.Solicitud;
import back.solicitudes.Repositories.ContenedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorService {

    @Autowired
    private ContenedorRepository contenedorRepository;
    @Autowired
    private ClienteService clienteService;

    // Métodos que retornan DTOs
    public List<ContenedorResumenDTO> findAllDTO() {
        List<Contenedor> contenedores = contenedorRepository.findAll();
        return ContenedorMapper.INSTANCE.contenedorToResumenDTO(contenedores);
    }

    public ContenedorDetalleDTO findByIdDTO(UUID id) {
        Contenedor contenedor = contenedorRepository.findById(id).orElse(null);
        if (contenedor == null) {
            return null;
        }
        return ContenedorMapper.INSTANCE.toDetalleDTO(contenedor);
    }

    public Contenedor createContenedor(ContenedorCreacionDTO dto) {

        Contenedor contenedor = new Contenedor();
        contenedor.setVolumen(dto.getVolumen());
        contenedor.setPeso(dto.getPeso());
        contenedor.setIdentificadorUnico(UUID.randomUUID());
        contenedor.setCliente(dto.getSolicitud().getCliente());
        contenedor.setSolicitud(dto.getSolicitud());
        contenedor.setEstado(EstadoContenedorEnum.EN_ORIGEN);
        return contenedorRepository.save(contenedor);

    }

    // Métodos legacy que retornan entidades
    public List<Contenedor> findAll() {
        return contenedorRepository.findAll();
    }

    public Contenedor findById(UUID id) {
        return contenedorRepository.findById(id).orElse(null);
    }

    public Contenedor save(Contenedor contenedor) {
        return contenedorRepository.save(contenedor);
    }

    public Contenedor update(UUID id, Contenedor contenedorDetails) {
        Contenedor contenedor = contenedorRepository.findById(id).orElse(null);
        if (contenedor != null) {
            contenedor.setIdentificadorUnico(contenedorDetails.getIdentificadorUnico());
            contenedor.setPeso(contenedorDetails.getPeso());
            contenedor.setVolumen(contenedorDetails.getVolumen());
            contenedor.setEstado(contenedorDetails.getEstado());
            return contenedorRepository.save(contenedor);
        }
        return null;
    }

    public Contenedor partialUpdate(UUID id, Contenedor contenedorDetails) {
        Contenedor contenedor = contenedorRepository.findById(id).orElse(null);
        if (contenedor != null) {
            if (contenedorDetails.getIdentificadorUnico() != null) {
                contenedor.setIdentificadorUnico(contenedorDetails.getIdentificadorUnico());
            }
            if (contenedorDetails.getPeso() != null) {
                contenedor.setPeso(contenedorDetails.getPeso());
            }
            if (contenedorDetails.getVolumen() != null) {
                contenedor.setVolumen(contenedorDetails.getVolumen());
            }
            if (contenedorDetails.getEstado() != null) {
                contenedor.setEstado(contenedorDetails.getEstado());
            }
            return contenedorRepository.save(contenedor);
        }
        return null;
    }

    public void delete(UUID id) {
        contenedorRepository.deleteById(id);
    }

    public Contenedor updateEstado(UUID id, String estadoUpdate) {
        Contenedor contenedor = contenedorRepository.findById(id).orElse(null);
        if (contenedor != null) {
            try {
                EstadoContenedorEnum nuevoEstado = EstadoContenedorEnum.valueOf(estadoUpdate.toUpperCase());
                contenedor.setEstado(nuevoEstado);
                return contenedorRepository.save(contenedor);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Estado no válido: " + estadoUpdate);
            }
        }
        return null;
    }

}
