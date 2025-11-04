package back.solicitudes.DTOs.contenedor;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorLocalizacionCreacionDTO {

    @NotNull(message = "El ID del contenedor es obligatorio")
    private UUID contenedorId;

    private String tipo;
    private UUID referenciaId; // Deposito o tramo
    private String descripcion;

    @NotNull
    private Double lat;

    @NotNull
    private Double lng;

    // La fechaRegistro se debe asignar en el servicio
}