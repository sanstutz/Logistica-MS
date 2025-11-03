package back.tarifas.mstarifas.models;


import jakarta.persistence.*;
import lombok.*;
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
    private double costoKmBase;

    @Column(name = "costo_por_km_camion")
    private double costoPorKmCamion;

    @Column(name = "consumo_combustible_total_litros")
    private double consumoCombustibleTotalLitros;

    @Column(name = "valor_litro_combustible")
    private double valorLitroCombustible;

    @Column(name = "costo_combustible_total")
    private double costoCombustibleTotal;

    @Column(name = "costo_estadia_total")
    private double costoEstadiaTotal;

    @Column(name = "costo_total")
    private double costoTotal;

    @Column(columnDefinition = "text")
    private String detalle;

    @Column(name = "fecha_calculo")
    private LocalDateTime fechaCalculo;
}

