package back.flota.msflota.DTOs.camion;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EstadoCamionUpdateDTO {
    @NotBlank
    private String estado;
}