package back.rutas.Models;


import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import back.rutas.DTOs.Tarifa.TramoTarifaDto;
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
        // calcular luego de añadir tramos
        this.tiempoEstimado = 0;
        this.tiempoReal = 0;
        this.costoEstimado = 0.0;
        this.costoReal = 0.0;
    }

    public void addTramo(Tramo tramo) throws InvalidTramoException {
        if (tramos == null) {
            tramos = new java.util.ArrayList<>();
        }
        if (validarTramo(tramo).isPresent()) {
            throw new InvalidTramoException("No se puede agregar el tramo a la ruta: " + validarTramo(tramo).get());
        }
        tramos.add(Math.min(tramo.getOrden() - 1, tramos.size()), tramo); // lo añade en su posicion de ser posible, sino al final
        cantidadTramos = tramos.size();
        cantidadDepositos += tramo.getCantidadDepositos();
        /*costoEstimado += tramo.getCostoAproximado();
        costoReal += tramo.getCostoReal();*/
        tiempoEstimado += tramo.getTiempoEstimado();
        tiempoReal += tramo.getTiempoReal();
    }

    public void removeTramo(Tramo tramo) throws EntityNotFoundException {
        boolean estaba = tramos.remove(tramo);
        if (!estaba) {
            throw new EntityNotFoundException("La ruta no contenia ese tramo");
        }
        cantidadTramos = tramos.size();
        cantidadDepositos -= tramo.getCantidadDepositos();
        /*costoEstimado -= tramo.getCostoAproximado();
        costoReal -= tramo.getCostoReal();*/
        tiempoEstimado -= tramo.getTiempoEstimado();
        tiempoReal -= tramo.getTiempoReal();
    }

    // intenta aplicar todos los tramos, no tira excepcion si alguno falla, solo lo ignora
    public void setTramos(List<Tramo> tramos) {
        if (this.tramos == null) {
            this.tramos = new java.util.ArrayList<>();
        }
        this.tramos.clear();
        try {
            for (Tramo tramo : tramos) {
                addTramo(tramo);
            }
        }
        catch (InvalidTramoException e) {
            System.out.println("Tramo invalido al setar tramos: " + e.getMessage());
        }
    }

    public boolean esPrimerTramo(Tramo tramo) {
        return tramo.getOrden() == 1;
    }

    public boolean esUltimoTramo(Tramo tramo) {
        if (tramos == null) {
            return false;
        }
        return tramos.stream().allMatch(t -> t.getOrden() <= tramo.getOrden()); // los evalua por orden
    }

    public void finalizarRuta(EstadoRuta finalizado) {
        this.estado = finalizado;
        for (Tramo tramo : tramos) {
            tiempoReal += tramo.getTiempoReal();
            // costoReal += tramo.getCostoReal();
        }
    }

    // no se pueden agregar dos tramos que incluyan origen o destino
    public Optional<String> validarTramo(Tramo tramo) {
        if (tramos.stream().anyMatch(t ->tramo.getOrden() == t.getOrden()))
            return Optional.of("Tramo con orden duplicado " + tramo.getOrden());
        if (tengoTramoUnico())
            return Optional.of("No se puede agregar otro tramo, ya existe un tramo unico origen-destino");
        if (tengoTramoFinal() && esUltimoTramo(tramo))
            return Optional.of("No se puede agregar otro tramo despues del tramo final");
        if (tramo.esOrigenDestino() && (tramos.size() > 0 || tramo.getOrden() != 1))
            return Optional.of("El tramo origen-destino debe ser el único tramo y tener orden 1");
        if (tramo.esOrigenDeposito() && (tramo.getOrden() != 1 || tengoTramoInicial()))
            return Optional.of("Solo puede haber un tramo origen y debe tener orden 1");
        if (tramo.esDepositoDestino() && (tengoTramoFinal() || !esUltimoTramo(tramo)))
            return Optional.of("Solo puede haber un tramo destino y debe ser el último tramo");
        return Optional.empty();
    }

    public boolean tengoTramoUnico() {
        return tramos.stream().anyMatch(tramo -> tramo.esOrigenDestino());
    }

    public boolean tengoTramoInicial() {
        return tramos.stream().anyMatch(tramo -> tramo.esOrigenDeposito());
    }

    public boolean tengoTramoFinal() {
        return tramos.stream().anyMatch(tramo -> tramo.esDepositoDestino());
    }

    public List<TramoTarifaDto> calcularTramosYEstadiasEstimadas() {
        List<TramoTarifaDto> estadias = new ArrayList<>();
        for (int i = 0; i < tramos.size(); i++) {
            Tramo tramo = tramos.get(i);
            int duracion = 0;
            if (!esUltimoTramo(tramo)) {
                Tramo tramoSiguiente = tramos.get(i + 1);
                duracion = Math.ceilDiv((int) Duration.between(tramo.getFechaEstimadaFin(), tramoSiguiente.getFechaEstimadaInicio()).toSeconds(),86400);
            }
            estadias.add(TramoTarifaDto.builder()
                    .depositoDestino(tramo.getDepositoDestinoId())
                    .diasEstadia(duracion)
                    .distanciaKm(tramo.getDistancia())
                    .build()
            );

        }
        return estadias;
    }

    public List<TramoTarifaDto> calcularTramosYEstadiasReales() {
        List<TramoTarifaDto> estadias = new ArrayList<>();
        for (int i = 0; i < tramos.size(); i++) {
            Tramo tramo = tramos.get(i);
            int duracion = 0;
            if (!esUltimoTramo(tramo)) {
                Tramo tramoSiguiente = tramos.get(i + 1);
                duracion = Math.ceilDiv((int) Duration.between(tramo.getFechaEstimadaFin(), tramoSiguiente.getFechaEstimadaInicio()).toSeconds(),86400);
            }
            // falta consumo promedio
            estadias.add(TramoTarifaDto.builder()
                    .depositoDestino(tramo.getDepositoDestinoId())
                    .diasEstadia(duracion)
                    .distanciaKm(tramo.getDistancia())
                    .camionId(tramo.getCamionId())
                    .build()
            );
        }
        return estadias;
    }

    public class InvalidTramoException extends RuntimeException {
        public InvalidTramoException(String message) {
            super(message);
        }
    }
}
