package back.rutas.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Punto {
    double latitud;
    double longitud;
    String descripcion; // dirección textual o nombre
}
