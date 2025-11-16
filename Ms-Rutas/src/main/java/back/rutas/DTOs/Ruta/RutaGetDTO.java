package back.rutas.DTOs.Ruta;

import java.util.UUID;

import back.rutas.Models.EstadoRuta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutaGetDTO {
    private UUID id;
    private UUID solicitudId;
    private Integer cantidadTramos;
    private Integer cantidadDepositos;
    private EstadoRuta estado;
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
    private UUID groupId;
}
