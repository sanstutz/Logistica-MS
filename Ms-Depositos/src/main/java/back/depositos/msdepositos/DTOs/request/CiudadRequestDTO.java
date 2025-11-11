package back.depositos.msdepositos.DTOs.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CiudadRequestDTO {
    @NotBlank(message = "El nombre de la ciudad no puede estar vacío")
    private String nombre;
    @NotBlank(message = "La provincia no puede estar vacía")
    private String provincia;
    @NotBlank(message = "El país no puede estar vacío")
    private String pais;
    @NotNull(message = "La latitud no puede ser nula")
    private Double latitud;
    @NotNull(message = "La longitud no puede ser nula")
    private Double longitud;
}
