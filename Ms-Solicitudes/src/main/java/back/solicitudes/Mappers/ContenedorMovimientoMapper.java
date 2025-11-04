package back.solicitudes.Mappers;

import back.solicitudes.DTOs.contenedor.ContenedorMovimientoCreacionDTO;
import back.solicitudes.DTOs.contenedor.ContenedorMovimientoDTO;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.ContenedorMovimiento;

import java.util.List;

public class ContenedorMovimientoMapper {

    /**
     * Convierte un DTO de creación a una Entidad.
     * La fecha se debe poner en el servicio.
     */
    public static ContenedorMovimiento toEntity(ContenedorMovimientoCreacionDTO dto) {
        if (dto == null) {
            return null;
        }
        ContenedorMovimiento movimiento = new ContenedorMovimiento();
        movimiento.setTipo(dto.getTipo());
        movimiento.setReferenciaId(dto.getReferenciaId());
        movimiento.setOrigenLat(dto.getOrigenLat());
        movimiento.setOrigenLng(dto.getOrigenLng());
        movimiento.setDestinoLat(dto.getDestinoLat());
        movimiento.setDestinoLng(dto.getDestinoLng());

        // Asignamos el "proxy" del contenedor
        if (dto.getContenedorId() != null) {
            Contenedor contenedor = new Contenedor();
            contenedor.setId(dto.getContenedorId());
            movimiento.setContenedor(contenedor);
        }

        // El servicio debe hacer: movimiento.setFecha(LocalDateTime.now());
        return movimiento;
    }

    /**
     * Convierte una Entidad a un DTO de lectura.
     */
    public static ContenedorMovimientoDTO toDTO(ContenedorMovimiento movimiento) {
        if (movimiento == null) {
            return null;
        }
        ContenedorMovimientoDTO dto = new ContenedorMovimientoDTO();
        dto.setId(movimiento.getId());
        dto.setTipo(movimiento.getTipo());
        dto.setReferenciaId(movimiento.getReferenciaId());
        dto.setOrigenLat(movimiento.getOrigenLat());
        dto.setOrigenLng(movimiento.getOrigenLng());
        dto.setDestinoLat(movimiento.getDestinoLat());
        dto.setDestinoLng(movimiento.getDestinoLng());
        dto.setFecha(movimiento.getFecha());

        // Aplanamos la relación
        if (movimiento.getContenedor() != null) {
            dto.setContenedorId(movimiento.getContenedor().getId());
        }

        return dto;
    }

    /**
     * Convierte una lista de Entidades a una lista de DTOs.
     */
    public static List<ContenedorMovimientoDTO> toDTOList(List<ContenedorMovimiento> movimientos) {
        if (movimientos == null) {
            return null;
        }
        return movimientos.stream()
                .map(ContenedorMovimientoMapper::toDTO)
                .toList();
    }
}