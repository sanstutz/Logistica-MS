package back.rutas.DTOs.Tramo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class TramoCamionPatchDTO {
    @NotNull(message = "El ID del camión es obligatorio")
    public UUID camionId;
}
