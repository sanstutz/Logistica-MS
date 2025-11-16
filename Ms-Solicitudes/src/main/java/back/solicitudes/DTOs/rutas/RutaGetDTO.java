package back.solicitudes.DTOs.rutas;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

// DTO "espejo" del RutaGetDTO de Ms-Rutas
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutaGetDTO {
    private UUID id;
    private int cantidadTramos;
    private int cantidadDepositos;
    private String direccionOrigen;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private String direccionDestino;
    private Double latitudDestino;
    private Double longitudDestino;
    private Integer tiempoEstimado;
    private double costoEstimado;
    private Integer tiempoReal;
    private double costoReal;
}