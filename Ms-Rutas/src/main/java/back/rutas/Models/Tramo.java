package back.rutas.Models;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.UUID;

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

    @Column(name = "destino_direccion")
    private String direccionDestino;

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
}
