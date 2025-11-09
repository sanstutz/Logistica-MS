package back.solicitudes.DTOs.contenedor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorActualizacionDTO {
    @NotNull(message = "El ID del contenedor es obligatorio")
    private Double peso;

    @NotNull(message = "El volumen del contenedor es obligatorio")
    private Double volumen;
}
