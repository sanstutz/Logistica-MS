package back.solicitudes.DTOs.contenedor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorMovimientoDTO {

    private UUID id;
    private UUID contenedorId; // Aplanamos la relación
    private String tipo;
    private UUID referenciaId;
    private Double origenLat;
    private Double origenLng;
    private Double destinoLat;
    private Double destinoLng;
    private LocalDateTime fecha;
}