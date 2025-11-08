package back.solicitudes.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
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
    private UUID numeroSerial;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoSolicitudEnum estado;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EstadoSolicitudHistorial> historialEstados;

    private UUID rutaId; // relación lógica hacia otro microservicio
}