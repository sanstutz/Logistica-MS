package back.rutas.Models;


import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import back.rutas.Exceptions.DuplicateTramoException;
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
    private int cantidadTramos;
    
    @Column(name = "cantidad_depositos")
    private int cantidadDepositos;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estado_id", nullable = false)
    private EstadoRuta estado;

    @Column(name = "origen_direccion")
    private String direccionOrigen;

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

    @Column(name = "tiempo_estimado_min")
    private int tiempoEstimado;

    @Column(name = "costo_estimado")
    private BigDecimal costoEstimado;

    @Column(name = "tiempo_real_min")
    private int tiempoReal;

    @Column(name = "costo_real")
    private BigDecimal costoReal;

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
        this.costoEstimado = new BigDecimal(0);
        this.costoReal = new BigDecimal(0);
    }

    public void addTramo(Tramo tramo) throws DuplicateTramoException {
        if (!validarTramo(tramo)) {
            throw new DuplicateTramoException("No se puede agregar ese tipo de tramo a la ruta");
        }
        tramos.add(tramo.getOrden() - 1 < tramos.size() ? tramo.getOrden() - 1 : tramos.size(), tramo); // lo añade en su posicion de ser posible, sino al final
        cantidadTramos = tramos.size();
        cantidadDepositos += tramo.getCantidadDepositos();
        costoEstimado.add(tramo.getCostoAproximado());
        costoReal.add(tramo.getCostoReal());
        tiempoEstimado += tramo.getTiempoEstimado();
        tiempoReal += tramo.getTiempoReal();
    }

    public void removeTramo(Tramo tramo) throws EntityNotFoundException, IllegalStateException {
        if (estado.esEnCurso()) {
            throw new IllegalStateException("No se pueden eliminar tramos de una ruta en curso");
        }
        boolean estaba = tramos.remove(tramo);
        if (!estaba) {
            throw new EntityNotFoundException("La ruta no contenia ese tramo");
        }
        cantidadTramos = tramos.size();
        cantidadDepositos -= tramo.getCantidadDepositos();
        costoEstimado.subtract(tramo.getCostoAproximado());
        costoReal.subtract(tramo.getCostoReal());
        tiempoEstimado -= tramo.getTiempoEstimado();
        tiempoReal -= tramo.getTiempoReal();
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
            costoReal = costoReal.add(tramo.getCostoReal());
        }
    }

    // no se pueden agregar dos tramos que incluyan origen o destino
    public Boolean validarTramo(Tramo tramo) {
        return !tramos.stream().anyMatch(t ->tramo.getOrden() == t.getOrden()) && // se repite orden
        !(tramo.esOrigenDestino() && (tramos.size() > 0 || tramo.getOrden() != 1)) && // es origen-destino y ya hay tramos
        !(tramo.esOrigenDeposito() && (tramo.getOrden() != 1 || tengoTramoOrigenDeposito())) && // dos origenes o es el origen y no es el primero
        !(tramo.esDepositoDestino() && (tengoTramoDepositoDestino() || esUltimoTramo(tramo))); // dos destinos o es destino y no es el ultimo
    }

    public Boolean tengoTramoOrigenDestino() {
        return tramos.stream().anyMatch(tramo -> tramo.esOrigenDestino());
    }

    public Boolean tengoTramoOrigenDeposito() {
        return tramos.stream().anyMatch(tramo -> tramo.esOrigenDeposito());
    }

    public Boolean tengoTramoDepositoDestino() {
        return tramos.stream().anyMatch(tramo -> tramo.esDepositoDestino());
    }
}
