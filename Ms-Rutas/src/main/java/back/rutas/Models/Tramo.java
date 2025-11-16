package back.rutas.Models;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tramo")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Tramo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "ruta_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Ruta ruta;

    @Column(nullable = false)
    private Integer orden;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoTramo tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoTramo estado;

    @Column(name = "origen_lat")
    private Double latitudOrigen;

    @Column(name = "origen_lng")
    private Double longitudOrigen;

    @Column(name = "destino_lat")
    private Double latitudDestino;

    @Column(name = "destino_lng")
    private Double longitudDestino;

    @Column(name = "origen_descripcion")
    private String descripcionOrigen;

    @Column(name = "destino_descripcion")
    private String descripcionDestino;

    @Builder.Default
    @Column(name = "tiempo_estimado_min")
    private Integer tiempoEstimado = 0;

    @Builder.Default
    @Column(name = "tiempo_real_min")
    private Integer tiempoReal = 0;

    private Double distancia;

    @Builder.Default
    @Column(name = "costo_aproximado")
    private Double costoAproximado = 0.0;

    @Builder.Default
    @Column(name = "costo_real")
    private Double costoReal = 0.0;

    @Column(name = "fecha_estimada_inicio")
    private LocalDateTime fechaEstimadaInicio;

    @Column(name = "fecha_estimada_fin")
    private LocalDateTime fechaEstimadaFin;

    @Column(name = "fecha_real_inicio")
    private LocalDateTime fechaRealInicio;

    @Column(name = "fecha_real_fin")
    private LocalDateTime fechaRealFin;

    @Column(name = "camion_id")
    private UUID camionId;

    @Column(name = "deposito_origen_id")
    private UUID depositoOrigenId;

    @Column(name = "deposito_destino_id")
    private UUID depositoDestinoId;

    public void asignarCamion(UUID camionId, EstadoTramo estado) {
        this.camionId = camionId;
        this.estado = estado;
    }

    public void iniciarTramo(LocalDateTime fechaInicio, EstadoTramo estado) throws IllegalTramoStateException {
        if (this.estado != EstadoTramo.ASIGNADO) {
            throw new IllegalTramoStateException("El tramo debe tener un camion asignado para iniciar");
        }
        this.fechaRealInicio = fechaInicio;
        this.estado = estado;
    }

    public void finalizarTramo(LocalDateTime fechaFin, EstadoTramo estado) throws IllegalTramoStateException {
        if (this.estado != EstadoTramo.INICIADO) {
            throw new IllegalTramoStateException("El tramo debe estar en curso para finalizar");
        }
        this.fechaRealFin = fechaFin;
        this.estado = estado;
        this.tiempoReal = (int) ChronoUnit.MINUTES.between(this.fechaRealInicio, this.fechaRealFin);
        // this.costoReal = this.tiempoReal * COSTO_POR_MINUTO; // calcular costo real segun tiempo real y alguna tarifa
    }

    public int getCantidadDepositos() {
        if (esDepositoDeposito()) return 2;
        if (esOrigenDeposito() || esDepositoDestino()) return 1;
        return 0; // origen-destino
    }

    public Boolean esOrigenDestino() {
        return tipo == TipoTramo.ORIGEN_DESTINO;
    }

    public Boolean esOrigenDeposito() {
        return tipo == TipoTramo.ORIGEN_DEPOSITO;
    }

    public Boolean esDepositoDeposito() {
        return tipo == TipoTramo.DEPOSITO_DEPOSITO;
    }

    public Boolean esDepositoDestino() {
        return tipo == TipoTramo.DEPOSITO_DESTINO;
    }

    // Excepción personalizada interna
    public static class IllegalTramoStateException extends RuntimeException {
        public IllegalTramoStateException(String message) {
            super(message);
        }
    }
}
