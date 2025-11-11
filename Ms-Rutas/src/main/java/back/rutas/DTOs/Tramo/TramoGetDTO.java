package back.rutas.DTOs.Tramo;

import java.time.LocalDate;
import java.util.UUID;

import back.rutas.Models.EstadoTramo;
import back.rutas.Models.TipoTramo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TramoGetDTO {
    private UUID id;
    private Double orden;
    private TipoTramo tipo;
    private EstadoTramo estado;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private Double latitudDestino;
    private Double longitudDestino;
    private String descripcionOrigen;
    private String descripcionDestino;
    private Integer tiempoEstimado;
    private Integer tiempoReal;
    private Double costoAproximado;
    private Double costoReal;
    private LocalDate fechaEstimadaInicio;
    private LocalDate fechaEstimadaFin;
    private LocalDate fechaRealInicio;
    private LocalDate fechaRealFin;
    private UUID camionId;
    private UUID depositoOrigenId;
    private UUID depositoDestinoId;
}
