package back.rutas.DTOs.Tramo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

import back.rutas.DTOs.EstadoTramo.EstadoTramoDTO;
import back.rutas.DTOs.TipoTramo.TipoTramoDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TramoGetDTO {
    private UUID id;
    private int orden;
    private TipoTramoDTO tipo;
    private EstadoTramoDTO estado;
    private double latitudOrigen;
    private double longitudOrigen;
    private double latitudDestino;
    private double longitudDestino;
    private String descripcionOrigen;
    private String descripcionDestino;
    private int tiempoEstimado;
    private int tiempoReal;
    private BigDecimal costoAproximado;
    private BigDecimal costoReal;
    private Date fechaEstimadaInicio;
    private Date fechaEstimadaFin;
    private Date fechaRealInicio;
    private Date fechaRealFin;
    private UUID camionId;
    private UUID depositoOrigenId;
    private UUID depositoDestinoId;
}
