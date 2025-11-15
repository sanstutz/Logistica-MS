package back.tarifas.mstarifas.DTOs;

import back.tarifas.mstarifas.models.TipoCalculo; // Importamos el Enum
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CalculoCostoDTO {
    private UUID id;
    private UUID solicitudId;
    private UUID rutaId;
    private TipoCalculo tipoCalculo; // MapStruct mapea Enum a Enum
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