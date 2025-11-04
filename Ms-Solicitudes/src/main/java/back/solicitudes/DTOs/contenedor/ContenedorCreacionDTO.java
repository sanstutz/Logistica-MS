package back.solicitudes.DTOs.contenedor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorCreacionDTO {

    @NotBlank(message = "El identificador único es obligatorio")
    private String identificadorUnico;

    @NotNull(message = "El ID del cliente es obligatorio")
    private UUID clienteId;

    @NotNull(message = "El ID del estado es obligatorio")
    private Long estadoId;

    @NotNull
    @Positive(message = "El peso debe ser positivo")
    private Double peso;

    @NotNull
    @Positive(message = "El volumen debe ser positivo")
    private Double volumen;
}