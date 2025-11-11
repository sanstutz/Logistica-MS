package back.rutas.DTOs.Ruta;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RutaEstadoDTO {
    @NotBlank(message = "El estado de la ruta es obligatorio")
    private String estado;
}
