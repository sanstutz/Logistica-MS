package back.solicitudes.DTOs.solicitud;

import back.solicitudes.Models.EstadoSolicitudEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class SolicitudResumenDTO {
    private UUID id;
    private String numeroSerial;

    private EstadoSolicitudEnum estado;

    private String origenDireccion;
    private String destinoDireccion;

    private Double costoEstimado;
    private Double costoFinal;

    private LocalDateTime fechaSolicitud;
}
