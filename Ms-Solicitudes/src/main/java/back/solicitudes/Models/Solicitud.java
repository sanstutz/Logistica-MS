package back.solicitudes.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "solicitud")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Solicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String numeroSerial;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;


    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "contenedor_id", nullable = true)
    private Contenedor contenedor;

    private String origenDireccion;
    private Double origenLat;
    private Double origenLng;
    private String destinoDireccion;
    private Double destinoLat;
    private Double destinoLng;

    private LocalDateTime fechaSolicitud;

    private Double costoEstimado;
    private Integer tiempoEstimadoMin;
    private Double costoFinal;
    private Integer tiempoRealMin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_id")
    private EstadoSolicitud estado;

    private UUID rutaId; // relación lógica hacia otro microservicio
}