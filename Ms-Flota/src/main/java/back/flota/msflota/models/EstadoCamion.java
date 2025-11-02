package back.flota.msflota.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "estado_camion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoCamion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;
}