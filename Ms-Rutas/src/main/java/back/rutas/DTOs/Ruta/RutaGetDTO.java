package back.rutas.DTOs.Ruta;

import java.math.BigDecimal;
import java.util.UUID;

import back.rutas.DTOs.EstadoRuta.EstadoRutaDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutaGetDTO {
    private UUID id;
    private UUID solicitudId;
    private int cantidadTramos;
    private int cantidadDepositos;
    private EstadoRutaDTO estado;
    private String direccionOrigen;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private String direccionDestino;
    private Double latitudDestino;
    private Double longitudDestino;
    private Integer tiempoEstimado;
    private BigDecimal costoEstimado;
    private Integer tiempoReal;
    private BigDecimal costoReal;
}

