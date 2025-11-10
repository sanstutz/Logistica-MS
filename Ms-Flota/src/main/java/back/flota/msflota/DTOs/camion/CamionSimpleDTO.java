package back.flota.msflota.DTOs.camion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CamionSimpleDTO {
    private UUID id;
    private String dominio;
    private String marca;
    private String modelo;
    private Integer anio;
    private Double capacidadPeso;
    private Double capacidadVolumen;
    private Double consumoPromedioLitro;
    private Double costoBaseKm;
}
