package back.solicitudes.DTOs.contenedor;

import back.solicitudes.DTOs.cliente.ClienteResumenDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.Models.EstadoContenedorEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorDetalleDTO {

    private UUID id;
    private String identificadorUnico;

    private ClienteResumenDTO cliente;
    private SolicitudResumenDTO solicitud;

    private Double peso;
    private Double volumen;
    private EstadoContenedorEnum estado;
}