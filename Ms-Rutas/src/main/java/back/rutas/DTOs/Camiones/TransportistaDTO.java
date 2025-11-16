package back.rutas.DTOs.Camiones;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransportistaDTO {

    @NotNull(message = "El ID del transportista no puede ser nulo")
    private UUID id;
}
