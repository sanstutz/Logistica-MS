package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorDetalleDTO;
import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoContenedor;

import java.util.List;

public class ContenedorMapper {

    public static ContenedorResumenDTO contenedorToContenedorResumenDTO(Contenedor contenedor) {
        if (contenedor == null) {
            return null;
        }
        ContenedorResumenDTO dto = new ContenedorResumenDTO();
        dto.setId(contenedor.getId());
        dto.setIdentificadorUnico(contenedor.getIdentificadorUnico());
        dto.setVolumen(contenedor.getVolumen());

        EstadoContenedor estado = contenedor.getEstado();
        dto.setEstadoNombre(estado != null ? estado.getNombre() : "Sin estado");

        dto.setPeso(contenedor.getPeso());
        return dto;
    }

    public static List<ContenedorResumenDTO> contenedorToResumenDTO(List<Contenedor> contenedores) {
        if (contenedores == null) {
            return null;
        }
        return contenedores.stream()
                .map(ContenedorMapper::contenedorToContenedorResumenDTO)
                .toList();
    }

    public static Contenedor toEntity(ContenedorCreacionDTO dto) {
        if (dto == null) {
            return null;
        }
        Contenedor contenedor = new Contenedor();
        contenedor.setIdentificadorUnico(dto.getIdentificadorUnico());
        contenedor.setPeso(dto.getPeso());
        contenedor.setVolumen(dto.getVolumen());

        if (dto.getClienteId() != null) {
            Cliente cliente = new Cliente();
            cliente.setId(dto.getClienteId());
            contenedor.setCliente(cliente);
        }

        if (dto.getEstadoId() != null) {
            EstadoContenedor estado = new EstadoContenedor();
            estado.setId(dto.getEstadoId());
            contenedor.setEstado(estado);
        }

        return contenedor;
    }

    public static ContenedorDetalleDTO toDetalleDTO(Contenedor contenedor) {
        if (contenedor == null) {
            return null;
        }
        ContenedorDetalleDTO dto = new ContenedorDetalleDTO();
        dto.setId(contenedor.getId());
        dto.setIdentificadorUnico(contenedor.getIdentificadorUnico());
        dto.setPeso(contenedor.getPeso());
        dto.setVolumen(contenedor.getVolumen());

        EstadoContenedor estado = contenedor.getEstado();
        dto.setEstadoNombre(estado != null ? estado.getNombre() : "Sin estado");

        // --- Aquí llamamos estáticamente a los otros mappers ---
        if (contenedor.getCliente() != null) {
            dto.setCliente(ClienteMapper.clienteToClienteDTO(contenedor.getCliente()));
        }
        if (contenedor.getSolicitud() != null) {
            dto.setSolicitud(SolicitudMapper.solicitudToSolicitudResumenDTO(contenedor.getSolicitud()));
        }

        return dto;
    }
}