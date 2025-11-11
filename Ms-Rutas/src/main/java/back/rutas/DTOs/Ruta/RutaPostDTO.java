package back.rutas.DTOs.Ruta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutaPostDTO {
    @NotNull(message = "El ID de la solicitud es obligatorio")
    private UUID solicitudId;
    @NotBlank(message = "La dirección de origen es obligatoria")
    private String direccionOrigen;
    @NotBlank(message = "La dirección de destino es obligatoria")
    private String direccionDestino;
    @NotNull(message = "La latitud de origen es obligatoria")
    private Double latitudOrigen;
    @NotNull(message = "La longitud de origen es obligatoria")
    private Double longitudOrigen;
    @NotNull(message = "La latitud de destino es obligatoria")
    private Double latitudDestino;
    @NotNull(message = "La longitud de destino es obligatoria")
    private Double longitudDestino;
}
