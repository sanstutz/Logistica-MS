package back.depositos.msdepositos.Models;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "contenedor_en_deposito")
public class ContenedorEnDeposito {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "deposito_id", nullable = false)
    private UUID depositoId;

    @Column(name = "contenedor_id", nullable = false)
    private UUID contenedorId;

    @Column(name = "tramo_origen_id")
    private UUID tramoOrigenId;

    @Column(name = "tramo_destino_id")
    private UUID tramoDestinoId;

    @Column(name = "fecha_ingreso")
    private LocalDateTime fechaIngreso;

    @Column(name = "fecha_salida")
    private LocalDateTime fechaSalida;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_actual")
    private EstadoContenedor estadoActual;
}
