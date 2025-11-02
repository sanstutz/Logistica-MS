package back.flota.msflota.models;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;


@Entity
@Table(name = "camiones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Camion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 20, unique = true)
    private String dominio;

    @Column(nullable = false, length = 100)
    private String marca;

    @Column(nullable = false, length = 100)
    private String modelo;

    private Integer anio;

    @Column(name = "capacidad_peso", nullable = false)
    private Double capacidadPeso;

    @Column(name = "capacidad_volumen", nullable = false)
    private Double capacidadVolumen;

    @Column(name = "consumo_promedio_litro", nullable = false)
    private Double consumoPromedioLitro;

    @Column(name = "costo_base_km", nullable = false)
    private Double costoBaseKm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado", nullable = false)
    private EstadoCamion estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportista_id", nullable = false)
    private Transportista transportista;
}