package back.solicitudes.DTOs.solicitud;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionActual {
    public String descripcion;
    public Double lat;
    public Double lon;
}
