package back.rutas.Models;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

import back.rutas.Exceptions.IllegalTramoStateException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tramo")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Tramo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "ruta_id", nullable = false)
    private Ruta ruta;

    @Column(nullable = false)
    private int orden;

    @ManyToOne
    @JoinColumn(name = "tipo_id", nullable = false)
    private TipoTramo tipo;

    @ManyToOne
    @JoinColumn(name = "estado_id", nullable = false)
    private EstadoTramo estado;

    @Column(name = "origen_lat")
    private double latitudOrigen;

    @Column(name = "origen_lng")
    private double longitudOrigen;

    @Column(name = "destino_lat")
    private double latitudDestino;

    @Column(name = "destino_lng")
    private double longitudDestino;

    @Column(name = "origen_descripcion")
    private String descripcionOrigen;

    @Column(name = "destino_descripcion")
    private String descripcionDestino;

    @Column(name = "tiempo_estimado_min")
    private int tiempoEstimado;

    @Column(name = "tiempo_real_min")
    private int tiempoReal;

    @Column(name = "costo_aproximado")
    private BigDecimal costoAproximado;

    @Column(name = "costo_real")
    private BigDecimal costoReal;

    @Column(name = "fecha_estimada_inicio")
    private Date fechaEstimadaInicio;

    @Column(name = "fecha_estimada_fin")
    private Date fechaEstimadaFin;

    @Column(name = "fecha_real_inicio")
    private Date fechaRealInicio;

    @Column(name = "fecha_real_fin")
    private Date fechaRealFin;

    @Column(name = "camion_id")
    private UUID camionId;

    @Column(name = "deposito_origen_id")
    private UUID depositoOrigenId;

    @Column(name = "deposito_destino_id")
    private UUID depositoDestinoId;

    public Tramo(Ruta ruta, int orden, TipoTramo tipo, EstadoTramo estado, double latitudOrigen, double longitudOrigen, double latitudDestino, double longitudDestino,
                String descripcionOrigen, String descripcionDestino, int duracion, UUID depositoOrigenId, UUID depositoDestinoId) {
        this.ruta = ruta;
        this.orden = orden;
        this.tipo = tipo;
        this.estado = estado;
        this.latitudOrigen = latitudOrigen;
        this.latitudDestino = latitudDestino;
        this.longitudOrigen = longitudOrigen;
        this.longitudDestino = longitudDestino;
        this.descripcionOrigen = descripcionOrigen;
        this.descripcionDestino = descripcionDestino;
        this.depositoOrigenId = depositoOrigenId;
        this.depositoDestinoId = depositoDestinoId;
        // calcular con google maps
        this.tiempoEstimado = duracion;
        this.tiempoReal = 0;
        this.costoAproximado = new BigDecimal(0);
        this.costoReal = new BigDecimal(0);
        this.fechaEstimadaInicio = new Date();
        this.fechaEstimadaFin = new Date();
        // fechas reales = null => todavia no inicio/finalizo
    }

    public void asignarCamion(UUID camionId, EstadoTramo estado) {
        this.camionId = camionId;
        this.estado = estado;
    }

    public void iniciarTramo(Date fechaInicio, EstadoTramo estado) throws IllegalTramoStateException {
        if (!this.estado.esAsignado()) {
            throw new IllegalTramoStateException("El tramo debe tener un camion asignado para iniciar");
        }
        this.fechaRealInicio = fechaInicio;
        this.estado = estado;
    }

    public void finalizarTramo(Date fechaFin, EstadoTramo estado) throws IllegalTramoStateException {
        if (!this.estado.esEnCurso()) {
            throw new IllegalTramoStateException("El tramo debe estar en curso para finalizar");
        }
        this.fechaRealFin = fechaFin;
        this.estado = estado;
        this.tiempoReal = (int) ((fechaFin.getTime() - this.fechaRealInicio.getTime()) / (1000 * 60)); // en minutos
        // this.costoReal = this.tiempoReal * COSTO_POR_MINUTO; // calcular costo real segun tiempo real y alguna tarifa
    }

    public int getCantidadDepositos() {
        if (esDepositoDeposito()) return 2;
        if (esOrigenDeposito() || esDepositoDestino()) return 1;
        return 0; // origen-destino
    }

    public Boolean esOrigenDestino() {
        return tipo.esOrigenDestino();
    }

    public Boolean esOrigenDeposito() {
        return tipo.esOrigenDeposito();
    }

    public Boolean esDepositoDeposito() {
        return tipo.esDepositoDeposito();
    }

    public Boolean esDepositoDestino() {
        return tipo.esDepositoDestino();
    }
}
