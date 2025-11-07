package back.flota.msflota.DTOs.camion;

import back.flota.msflota.DTOs.estadoCamion.EstadoCamionDTO;
import back.flota.msflota.DTOs.transportista.TransportistaSimpleDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CamionDetalleDTO {

    private UUID id;
    private String dominio;
    private String marca;
    private String modelo;
    private Integer anio;
    private Double capacidadPeso;
    private Double capacidadVolumen;
    private Double consumoPromedioLitro;
    private Double costoBaseKm;
    private EstadoCamionDTO estado;
    private TransportistaSimpleDTO transportista;
}


