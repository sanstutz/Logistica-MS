package back.solicitudes.DTOs.contenedor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorActualizacionParcialDTO {
    private Double peso;
    private Double volumen;
}
