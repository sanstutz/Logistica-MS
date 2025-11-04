package back.solicitudes.DTOs.solicitud;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoSolicitudHistorialCreacionDTO {

    @NotNull(message = "El ID de la solicitud es obligatorio")
    private UUID solicitudId;

    @NotNull(message = "El ID del estado es obligatorio")
    private Long estadoId;

    // Las fechas (inicio y fin) se manejan 100% en el servicio
}