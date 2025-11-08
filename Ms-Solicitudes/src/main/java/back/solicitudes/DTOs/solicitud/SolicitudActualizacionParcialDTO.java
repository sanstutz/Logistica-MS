package back.solicitudes.DTOs.solicitud;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudActualizacionParcialDTO {
    private UUID clienteId;

    private String origenDireccion;

    private Double origenLat;

    private Double origenLng;

    private String destinoDireccion;

    private Double destinoLat;

    private Double destinoLng;
}
