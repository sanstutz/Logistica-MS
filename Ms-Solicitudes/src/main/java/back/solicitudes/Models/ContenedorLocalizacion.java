package back.solicitudes.Models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "contenedor_localizacion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContenedorLocalizacion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contenedor_id")
    private Contenedor contenedor;

    private String tipo;
    private UUID referenciaId; // Deposito o tramo
    private String descripcion;
    private Double lat;
    private Double lng;
    private LocalDateTime fechaRegistro;
}