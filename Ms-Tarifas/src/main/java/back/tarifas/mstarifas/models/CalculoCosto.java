package back.tarifas.mstarifas.models;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "calculo_costo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculoCosto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "solicitud_id", nullable = false)
    private UUID solicitudId;

    @Column(name = "ruta_id", nullable = false)
    private UUID rutaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_calculo", nullable = false)
    private TipoCalculo tipoCalculo;

    @Column(name = "distancia_total_km")
    private double distanciaTotalKm;

    @Column(name = "peso_contenedor_kg")
    private double pesoContenedorKg;

    @Column(name = "volumen_contenedor_m3")
    private double volumenContenedorM3;

    @Column(name = "costo_km_base")
    private BigDecimal costoKmBase;

    @Column(name = "costo_por_km_camion")
    private BigDecimal costoPorKmCamion;

    @Column(name = "consumo_combustible_total_litros")
    private double consumoCombustibleTotalLitros;

    @Column(name = "valor_litro_combustible")
    private BigDecimal valorLitroCombustible;

    @Column(name = "costo_combustible_total")
    private BigDecimal costoCombustibleTotal;

    @Column(name = "costo_estadia_total")
    private BigDecimal costoEstadiaTotal;

    @Column(name = "costo_total")
    private BigDecimal costoTotal;

    @Column(columnDefinition = "text")
    private String detalle;

    @Column(name = "fecha_calculo")
    private LocalDateTime fechaCalculo;

    public CalculoCosto(UUID solicitudId, UUID rutaId, TipoCalculo tipoCalculo, double distanciaTotalKm,
            double pesoContenedorKg, double volumenContenedorM3, BigDecimal costoKmBase, BigDecimal costoPorKmCamion,
            double consumoCombustibleTotalLitros, BigDecimal valorLitroCombustible, BigDecimal costoEstadiaTotal,
            String detalle, LocalDateTime fechaCalculo) {
        this.solicitudId = solicitudId;
        this.rutaId = rutaId;
        this.tipoCalculo = tipoCalculo;
        this.distanciaTotalKm = distanciaTotalKm;
        this.pesoContenedorKg = pesoContenedorKg;
        this.volumenContenedorM3 = volumenContenedorM3;
        this.costoKmBase = costoKmBase;
        this.costoPorKmCamion = costoPorKmCamion;
        this.consumoCombustibleTotalLitros = consumoCombustibleTotalLitros;
        this.valorLitroCombustible = valorLitroCombustible;
        this.costoCombustibleTotal = valorLitroCombustible.multiply(BigDecimal.valueOf(consumoCombustibleTotalLitros));
        this.costoEstadiaTotal = costoEstadiaTotal;
        this.costoTotal = costoEstadiaTotal.add(costoCombustibleTotal)
                .add((tipoCalculo == TipoCalculo.ESTIMADO ? costoKmBase : costoPorKmCamion)
                        .multiply(BigDecimal.valueOf(distanciaTotalKm)));
        this.detalle = detalle;
        this.fechaCalculo = fechaCalculo;
    }
}
