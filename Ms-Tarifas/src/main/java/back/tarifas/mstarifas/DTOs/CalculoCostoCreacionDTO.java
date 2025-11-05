package back.tarifas.mstarifas.DTOs;

import back.tarifas.mstarifas.models.TipoCalculo; // Importamos el Enum
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class CalculoCostoCreacionDTO {

    @NotNull
    private UUID solicitudId;

    @NotNull
    private UUID rutaId;

    @NotNull
    private TipoCalculo tipoCalculo;

    private double distanciaTotalKm;
    private double pesoContenedorKg;
    private double volumenContenedorM3;
    private double costoKmBase;
    private double costoPorKmCamion;
    private double consumoCombustibleTotalLitros;
    private double valorLitroCombustible;
    private double costoCombustibleTotal;
    private double costoEstadiaTotal;
    private double costoTotal;
    private String detalle;
}