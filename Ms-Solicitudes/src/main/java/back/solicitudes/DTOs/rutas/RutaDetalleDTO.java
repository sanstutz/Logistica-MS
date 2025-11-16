package back.solicitudes.DTOs.rutas;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutaDetalleDTO {
    private UUID id;
    private UUID solicitudId;
    private Integer cantidadTramos;
    private Integer cantidadDepositos;
    private String estado;
    private String direccionOrigen;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private String direccionDestino;
    private Double latitudDestino;
    private Double longitudDestino;
    private Integer tiempoEstimado;
    private Double costoEstimado;
    private Integer tiempoReal;
    private Double costoReal;
    private List<TramoGetDTO> tramos;
}