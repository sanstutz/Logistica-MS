package back.flota.msflota.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "transportistas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transportista {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = true)
    private UUID keycloakId;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, length = 20, unique = true)
    private Integer dni;

    @Column(nullable = false, length = 50)
    private String telefono;

    @Column(nullable = false, length = 150, unique = true)
    private String email;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "transportista", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Camion> camiones;
}