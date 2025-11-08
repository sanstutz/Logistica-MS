package back.solicitudes.DTOs.solicitud;

import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.Contenedor;
import back.solicitudes.Models.EstadoSolicitudEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudDTO {
    private UUID id;

    private String numeroSerial;

    private UUID clienteId;

    private UUID contenedorId;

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
