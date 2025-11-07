package back.flota.msflota.DTOs.camion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CamionCreateDTO {

    @NotBlank(message = "El dominio no puede estar vacío")
    @Size(max = 10, message = "El dominio no puede tener más de 10 caracteres")
    private String dominio;

    @NotBlank(message = "La marca no puede estar vacía")
    @Size(max = 50, message = "La marca no puede tener más de 50 caracteres")
    private String marca;

    @NotBlank(message = "El modelo no puede estar vacío")
    @Size(max = 50, message = "El modelo no puede tener más de 50 caracteres")
    private String modelo;

    @NotNull(message = "El año no puede ser nulo")
    private Integer anio;
    @NotNull(message = "La capacidad de peso no puede ser nula")
    private Double capacidadPeso;
    @NotNull(message = "La capacidad de volumen no puede ser nula")
    private Double capacidadVolumen;
    @NotNull(message = "El consumo promedio por litro no puede ser nulo")
    private Double consumoPromedioLitro;
    @NotNull(message = "El costo base por km no puede ser nulo")
    private Double costoBaseKm;
    private UUID transportistaId;
}

