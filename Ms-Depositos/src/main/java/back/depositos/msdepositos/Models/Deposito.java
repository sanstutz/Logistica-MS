package back.depositos.msdepositos.Models;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "deposito")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Deposito {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String direccion;

    @Column(nullable = false)
    private Double latitud;

    @Column(nullable = false)
    private Double longitud;

    @ManyToOne
    @JoinColumn(name = "ciudad_id")
    private Ciudad ciudad;

    @Column(name = "capacidad")
    private Double capacidad;

    @Column(name = "costo_estadia_diaria")
    private double costoEstadiaDiaria;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoDeposito estado;

    @Column
    private String observaciones;

    @OneToMany(mappedBy = "depositoId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ContenedorEnDeposito> contenedoresEnDeposito = new ArrayList<>();
}
