package back.rutas.Models;


import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "rutas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ruta {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // private String nombre;

    @Column(name = "solicitud_id")
    private UUID solicitudId;

    @Column(name = "cantidad_tramos", nullable = false)
    private Integer cantidadTramos;
    
    @Column(name = "cantidad_depositos")
    private Integer cantidadDepositos;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoRuta estado;

    @Column(name = "origen_direccion")
    private String direccionOrigen;

    @Column(name = "origen_lat")
    private Double latitudOrigen;

    @Column(name = "origen_lng")
    private Double longitudOrigen;

    @Column(name = "destino_direccion")
    private String direccionDestino;

    @Column(name = "destino_lat")
    private Double latitudDestino;

    @Column(name = "destino_lng")
    private Double longitudDestino;

    @Column(name = "tiempo_estimado_min")
    private Integer tiempoEstimado;

    @Column(name = "costo_estimado")
    private Double costoEstimado;

    @Column(name = "tiempo_real_min")
    private Integer tiempoReal;

    @Column(name = "costo_real")
    private Double costoReal;

    @OneToMany(mappedBy = "ruta", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<Tramo> tramos;

    public Ruta(UUID solicitud, EstadoRuta estado, String direccionOrigen, String direccionDestino, double latitudOrigen, double longitudOrigen, double latitudDestino,
                double longitudDestino) {
        this.solicitudId = solicitud;
        this.cantidadTramos = 0;
        this.cantidadDepositos = 0;
        this.estado = estado;
        this.direccionOrigen = direccionOrigen;
        this.latitudOrigen = latitudOrigen;
        this.longitudOrigen = longitudOrigen;
        this.direccionDestino = direccionDestino;
        this.latitudDestino = latitudDestino;
        this.longitudDestino = longitudDestino;
        // calcular con los tramos
        this.tiempoEstimado = 0;
        this.tiempoReal = 0;
        this.costoEstimado = 0.0;
        this.costoReal = 0.0;
    }

    public boolean esPrimerTramo(Tramo tramo) {
        return tramo.getOrden() == 1;
    }

    public boolean esUltimoTramo(Tramo tramo) {
        return tramos.stream().allMatch(t -> t.getOrden() <= tramo.getOrden()); // los evalua por orden
    }

    public void finalizarRuta(EstadoRuta finalizado) {
        this.estado = finalizado;
        for (Tramo tramo : tramos) {
            tiempoReal += tramo.getTiempoReal();
            costoReal = tramo.getCostoReal();
        }
    }

    // no se pueden agregar dos tramos que incluyan origen o destino
    public Boolean validarTramo(Tramo tramo) {
        return !tramos.stream().anyMatch(t ->tramo.getOrden() == t.getOrden()) && // se repite orden
        !(tengoTramoFinal() && esUltimoTramo(tramo)) && // ya hay tramo final y se quiere agregar otro posterior
        !(tramo.esOrigenDestino() && (tramos.size() > 0 || tramo.getOrden() != 1)) && // es origen-destino y ya hay tramos o no es el primero
        !(tramo.esOrigenDeposito() && (tramo.getOrden() != 1 || tengoTramoInicial())) && // dos origenes o es el origen y no es el primero
        !(tramo.esDepositoDestino() && (tengoTramoFinal() || !esUltimoTramo(tramo))); // dos destinos o es destino y no es el ultimo
    }

    public boolean tengoTramoInicial() {
        return tramos.stream().anyMatch(tramo -> tramo.esOrigenDeposito() || tramo.esOrigenDestino());
    }

    public boolean tengoTramoFinal() {
        return tramos.stream().anyMatch(tramo -> tramo.esDepositoDestino() || tramo.esOrigenDestino());
    }
}
