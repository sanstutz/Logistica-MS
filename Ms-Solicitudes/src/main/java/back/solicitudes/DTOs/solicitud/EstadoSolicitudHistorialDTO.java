package back.solicitudes.DTOs.solicitud;

import back.solicitudes.Models.EstadoSolicitudEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoSolicitudHistorialDTO {

    private UUID id;
    private EstadoSolicitudEnum estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
}