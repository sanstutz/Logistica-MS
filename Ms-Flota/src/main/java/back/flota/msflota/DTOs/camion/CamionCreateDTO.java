package back.flota.msflota.DTOs.camion;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CamionCreateDTO {

    @NotNull(message = "El ID del transportista no puede ser nulo")
    private UUID transportistaId;

    @NotBlank(message = "El dominio no puede estar vacío")
    @Size(max = 20, message = "El dominio no puede tener más de 20 caracteres")
    private String dominio;

    @NotBlank(message = "La marca no puede estar vacía")
    @Size(max = 100, message = "La marca no puede tener más de 100 caracteres")
    private String marca;

    @NotBlank(message = "El modelo no puede estar vacío")
    @Size(max = 100, message = "El modelo no puede tener más de 100 caracteres")
    private String modelo;

    @NotNull(message = "El año no puede ser nulo")
    @Min(value = 1900, message = "El año debe ser mayor o igual a 1900")
    private Integer anio;

    @NotNull(message = "La capacidad de peso no puede ser nula")
    @Positive(message = "La capacidad de peso debe ser positiva")
    private Double capacidadPeso;

    @NotNull(message = "La capacidad de volumen no puede ser nula")
    @Positive(message = "La capacidad de volumen debe ser positiva")
    private Double capacidadVolumen;

    @NotNull(message = "El consumo promedio por litro no puede ser nulo")
    @Positive(message = "El consumo promedio por litro debe ser positivo")
    private Double consumoPromedioLitro;

    @NotNull(message = "El costo base por km no puede ser nulo")
    @Positive(message = "El costo base por km debe ser positivo")
    private Double costoBaseKm;
}
