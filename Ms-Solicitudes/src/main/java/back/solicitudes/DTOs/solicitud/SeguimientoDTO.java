package back.solicitudes.DTOs.solicitud;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeguimientoDTO {
    private UUID solicitudId;
    private UUID contenedorId;
    private String estadoSolicitud;
    private String ubicacionActual;
    private Double LatitudActual;
    private Double LongitudActual;
    private List<EstadoSolicitudHistorialDTO> eventos;
}
