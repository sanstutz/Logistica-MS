package back.flota.msflota.DTOs.camion;

import jakarta.validation.constraints.Min;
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
@Builder
public class CamionUpdateDTO {
    
    @Size(max = 20, message = "El dominio no puede tener más de 20 caracteres")
    private String dominio;

    @Size(max = 100, message = "La marca no puede tener más de 100 caracteres")
    private String marca;

    @Size(max = 100, message = "El modelo no puede tener más de 100 caracteres")
    private String modelo;

    @Min(value = 1900, message = "El año debe ser mayor o igual a 1900")
    private Integer anio;

    @Positive(message = "La capacidad de peso debe ser positiva")
    private Double capacidadPeso;

    @Positive(message = "La capacidad de volumen debe ser positiva")
    private Double capacidadVolumen;

    @Positive(message = "El consumo promedio por litro debe ser positivo")
    private Double consumoPromedioLitro;

    @Positive(message = "El costo base por km debe ser positivo")
    private Double costoBaseKm;

    private Long estadoId;
    private UUID transportistaId;
}
