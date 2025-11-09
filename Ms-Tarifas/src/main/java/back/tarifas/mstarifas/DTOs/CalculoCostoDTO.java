package back.tarifas.mstarifas.DTOs;

import back.tarifas.mstarifas.models.TipoCalculo; // Importamos el Enum
import lombok.Data;

import java.math.BigDecimal;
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
    private BigDecimal costoKmBase;
    private BigDecimal costoPorKmCamion;
    private double consumoCombustibleTotalLitros;
    private BigDecimal valorLitroCombustible;
    private BigDecimal costoCombustibleTotal;
    private BigDecimal costoEstadiaTotal;
    private BigDecimal costoTotal;
    private String detalle;
    private LocalDateTime fechaCalculo;
}