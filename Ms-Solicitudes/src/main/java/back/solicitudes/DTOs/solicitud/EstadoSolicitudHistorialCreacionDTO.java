package back.solicitudes.DTOs.solicitud;

import back.solicitudes.Models.EstadoSolicitudEnum;
import back.solicitudes.Models.Solicitud;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoSolicitudHistorialCreacionDTO {
    @NotNull(message = "El ID de la solicitud es obligatorio")
    private Solicitud solicitud;

    @NotNull(message = "El estado es obligatorio")
    private EstadoSolicitudEnum estado;
}