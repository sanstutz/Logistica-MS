package back.rutas.DTOs.Ruta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostRutasTentativasDTO {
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
    @NotNull(message = "El ID de la solicitud es obligatorio")
    private UUID solicitudId;
}
