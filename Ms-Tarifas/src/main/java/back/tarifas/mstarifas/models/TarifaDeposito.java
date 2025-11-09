package back.tarifas.mstarifas.models;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tarifa_deposito")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarifaDeposito {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "deposito_id", nullable = false)
    private UUID depositoId;

    @Column(name = "costo_estadia_diaria", nullable = false)
    private BigDecimal costoEstadiaDiaria;

    @Column(name = "fecha_vigencia_desde")
    private LocalDate fechaVigenciaDesde;

    @Column(name = "fecha_vigencia_hasta")
    private LocalDate fechaVigenciaHasta;
}