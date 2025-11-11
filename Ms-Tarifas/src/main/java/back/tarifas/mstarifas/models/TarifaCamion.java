package back.tarifas.mstarifas.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tarifas_camiones")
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

    @Column(nullable = false, length = 100)
    private String descripcion;

    @Column(name = "costo_base_km", nullable = false)
    private double costoBaseKm;

    @Column(name = "multiplicador_capacidad", nullable = false)
    private double multiplicadorCapacidad;

    @Column(name = "capacidad_volumen_max", nullable = false)
    private double capacidadVolumenMax;

    @Column(name = "capacidad_peso_max", nullable = false)
    private double capacidadPesoMax;

    @Column(name = "fecha_vigencia_desde", nullable = false)
    private LocalDate fechaVigenciaDesde;

    @Column(name = "fecha_vigencia_hasta", nullable = true)
    private LocalDate fechaVigenciaHasta;
}
