package back.solicitudes.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "estado_solicitud_historial")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoSolicitudHistorial {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id")
    private Solicitud solicitud;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoSolicitudEnum estado;

    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
}