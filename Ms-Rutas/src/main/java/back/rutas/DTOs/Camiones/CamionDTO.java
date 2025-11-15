package back.rutas.DTOs.Camiones;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class CamionDTO {

    private UUID id;
    private String dominio;
    private String marca;
    private String modelo;
    private Integer anio;
    private Double capacidadPeso;
    private Double capacidadVolumen;
    private Double consumoPromedioLitro;
    private Double costoBaseKm;
    // private EstadoCamion estado;
    // private TransportistaSimpleDTO transportista;
}
