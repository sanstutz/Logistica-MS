package back.rutas.DTOs.Tramo;


import back.rutas.DTOs.Ruta.RutaGetDTO;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.TipoTramo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TramoDetalleDTO {
    private UUID id;

    private RutaGetDTO ruta;

    private Integer orden;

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
