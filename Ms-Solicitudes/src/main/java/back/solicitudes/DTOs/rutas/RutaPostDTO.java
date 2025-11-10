package back.solicitudes.DTOs.rutas;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO "espejo" del RutaPostDTO de Ms-Rutas
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutaPostDTO {
    private String solicitudId;
    private String direccionOrigen;
    private String direccionDestino;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private Double latitudDestino;
    private Double longitudDestino;
}