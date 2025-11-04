package back.solicitudes.DTOs.solicitud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudCreacionDTO {

    @NotNull(message = "El ID del cliente es obligatorio")
    private UUID clienteId;

    // Puede ser nulo si se asigna después
    private UUID contenedorId;

    @NotBlank(message = "La dirección de origen es obligatoria")
    private String origenDireccion;
    @NotNull(message = "La latitud de origen es obligatoria")
    private Double origenLat;
    @NotNull(message = "La longitud de origen es obligatoria")
    private Double origenLng;

    @NotBlank(message = "La dirección de destino es obligatoria")
    private String destinoDireccion;
    @NotNull(message = "La latitud de destino es obligatoria")
    private Double destinoLat;
    @NotNull(message = "La longitud de destino es obligatoria")
    private Double destinoLng;

    private UUID rutaId;
}