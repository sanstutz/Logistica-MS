package back.rutas.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DistanciaGetDTO {
    private double origenLat;
    private double origenLon;
    private double destinoLat;
    private double destinoLon;
}