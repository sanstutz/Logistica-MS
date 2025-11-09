package back.tarifas.mstarifas.models;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tarifa_contenedor")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarifaContenedor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String descripcion;

    @Column(name = "rango_volumen_min")
    private Double rangoVolumenMin;

    @Column(name = "rango_volumen_max")
    private Double rangoVolumenMax;

    @Column(name = "rango_peso_min")
    private Double rangoPesoMin;

    @Column(name = "rango_peso_max")
    private Double rangoPesoMax;

    @Column(name = "costo_km_base")
    private BigDecimal costoKmBase;

    @Column(name = "vigente_desde")
    private LocalDate vigenteDesde;

    @Column(name = "vigente_hasta")
    private LocalDate vigenteHasta;
}