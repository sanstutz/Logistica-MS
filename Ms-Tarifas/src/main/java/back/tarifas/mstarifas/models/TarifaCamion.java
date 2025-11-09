package back.tarifas.mstarifas.models;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tarifa_camion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarifaCamion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "camion_id", nullable = false)
    private UUID camionId;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @Column(name = "costo_base_km", nullable = false)
    private BigDecimal costoBaseKm;

    @Column(name = "multiplicador_capacidad")
    private Double multiplicadorCapacidad;

    @Column(name = "fecha_vigencia_desde")
    private LocalDate fechaVigenciaDesde;

    @Column(name = "fecha_vigencia_hasta")
    private LocalDate fechaVigenciaHasta;
}