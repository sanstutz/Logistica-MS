package back.solicitudes.DTOs.contenedor;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorMovimientoCreacionDTO {

    @NotNull(message = "El ID del contenedor es obligatorio")
    private UUID contenedorId;

    private String tipo;
    private UUID referenciaId; // ID de la solicitud o tramo

    @NotNull
    private Double origenLat;
    @NotNull
    private Double origenLng;

    @NotNull
    private Double destinoLat;
    @NotNull
    private Double destinoLng;

    // La fecha se asigna en el servicio
}