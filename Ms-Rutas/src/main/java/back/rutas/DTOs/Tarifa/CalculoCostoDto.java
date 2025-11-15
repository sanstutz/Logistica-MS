package back.rutas.DTOs.Tarifa;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class CalculoCostoDto {
    private UUID id;
    private UUID solicitudId;
    private UUID rutaId;
    private String tipoCalculo; // MapStruct mapea Enum a Enum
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
    private LocalDateTime fechaCalculo;
}
