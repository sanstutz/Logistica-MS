package back.solicitudes.DTOs.rutas;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RutaPostDTO {
    private UUID solicitudId;
    private String origenDireccion;
    private String destinoDireccion;
    private Double origenLat;
    private Double origenLng;
    private Double destinoLat;
    private Double destinoLng;
}