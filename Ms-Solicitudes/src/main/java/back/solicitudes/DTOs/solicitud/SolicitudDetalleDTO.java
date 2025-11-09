package back.solicitudes.DTOs.solicitud;

// Importa los DTOs de resumen de sus paquetes correctos
import back.solicitudes.DTOs.cliente.ClienteResumenDTO;
import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.DTOs.cliente.ClienteDTO;
import back.solicitudes.Models.EstadoSolicitud;
import back.solicitudes.Models.EstadoSolicitudEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudDetalleDTO {

    private UUID id;
    private String numeroSerial;

    private ClienteResumenDTO cliente;
    private ContenedorResumenDTO contenedor;

    private String origenDireccion;
    private Double origenLat;
    private Double origenLng;
    private String destinoDireccion;
    private Double destinoLat;
    private Double destinoLng;

    private LocalDateTime fechaSolicitud;
    private Double costoEstimado;
    private Integer tiempoEstimadoMin;
    private Double costoFinal;
    private Integer tiempoRealMin;
    private EstadoSolicitudEnum estado;
    private UUID rutaId;
}